package com.privacy.orderpay.service;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.common.PrivacyMask;
import com.privacy.orderpay.domain.notify.PaymentSuccessEvent;
import com.privacy.orderpay.domain.notify.SyncNotifyService;
import com.privacy.orderpay.domain.payment.PaymentFactory;
import com.privacy.orderpay.domain.payment.PaymentInitiatedEvent;
import com.privacy.orderpay.domain.payment.PaymentRequest;
import com.privacy.orderpay.domain.state.OrderStateMachine;
import com.privacy.orderpay.domain.state.OrderStatus;
import com.privacy.orderpay.dto.PayCallbackRequest;
import com.privacy.orderpay.dto.PayOrderRequest;
import com.privacy.orderpay.entity.Order;
import com.privacy.orderpay.entity.PaymentRecord;
import com.privacy.orderpay.mapper.OrderMapper;
import com.privacy.orderpay.mapper.PaymentRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final OrderMapper orders;
    private final PaymentRecordMapper payments;
    private final OrderStateMachine states;
    private final PaymentFactory factory;
    private final ApplicationEventPublisher events;
    private final SyncNotifyService syncNotify;
    private final PaymentMutex mutex;

    @Value("${payment.callback-secret}")
    private String callbackSecret;

    public record Receipt(String version, String orderNo, String status, BigDecimal payAmount,
                          String tradeNo, String channel, String userPhone, String bankCardNo) {}

    public Set<String> channels() {
        return factory.supportedChannels();
    }

    @Transactional
    public Receipt pay(PayOrderRequest request, String owner) {
        mutex.acquire(request.getOrderNo());
        return start(request, owner, "pay");
    }

    @Transactional
    public Receipt payV1(PayOrderRequest request, String owner) {
        mutex.acquire(request.getOrderNo());
        return start(request, owner, "v1");
    }

    @Transactional
    public Receipt payV2(PayOrderRequest request, String owner) {
        mutex.acquire(request.getOrderNo());
        return start(request, owner, "v2");
    }

    private Receipt start(PayOrderRequest request, String owner, String version) {
        var adapter = factory.getAdapter(request.getChannel());
        String card = "BANK".equals(adapter.channel()) ? request.getBankCardNo() : null;
        if ("BANK".equals(adapter.channel()) && (card == null || !card.matches("[0-9]{16,19}"))) {
            throw new BusinessException("请输入 16 至 19 位银行卡号");
        }
        Order order = orders.lock(request.getOrderNo(), owner);
        states.pay(order);
        var result = adapter.pay(PaymentRequest.builder().orderNo(order.getOrderNo())
                .amount(order.getPayAmount()).bankCardNo(card).build());
        if (!result.isSuccess()) throw new BusinessException("支付发起失败，请重试");

        PaymentRecord payment = new PaymentRecord();
        payment.setTradeNo(result.getTradeNo());
        payment.setOrderNo(order.getOrderNo());
        payment.setChannel(adapter.channel());
        payment.setBankCardNo(PrivacyMask.cardStore(card));
        payment.setPayStatus("INIT");
        payment.setCreatedAt(LocalDateTime.now());
        payments.insert(payment);

        if ("pay".equals(version)) {
            order.setUpdatedAt(LocalDateTime.now());
            orders.updateById(order);
            events.publishEvent(new PaymentInitiatedEvent(
                    this, order.getOrderNo(), payment.getTradeNo(), payment.getChannel(), owner));
        } else {
            complete(order, payment, version.equals("v1"));
        }
        return new Receipt(version, order.getOrderNo(), order.getStatus(), order.getPayAmount(),
                payment.getTradeNo(), payment.getChannel(), PrivacyMask.phone(order.getUserPhone()),
                PrivacyMask.card(payment.getBankCardNo()));
    }

    @Transactional
    public Order mockCallback(PayCallbackRequest request, String owner) {
        request.setSign(callbackSecret);
        if (request.getAmount() == null) {
            Order preview = orders.selectOne(OrderMapper.visible(owner).eq(Order::getOrderNo, request.getOrderNo()));
            if (preview != null) request.setAmount(preview.getPayAmount());
        }
        return callback(request, owner);
    }

    /** 模拟第三方回调失败：流水置 FAIL，订单关闭。 */
    @Transactional
    public Order mockFailCallback(PayCallbackRequest request, String owner) {
        Order order = orders.lock(request.getOrderNo(), owner);
        PaymentRecord record = payments.latest(order.getOrderNo());
        if (record == null || !record.getTradeNo().equals(request.getTradeNo())
                || !record.getChannel().equals(request.getChannel())) {
            throw new BusinessException("支付流水或渠道与订单不匹配，请刷新订单");
        }
        if (OrderStatus.PAID.equals(order.getStatus()) || OrderStatus.REFUNDED.equals(order.getStatus())
                || OrderStatus.REFUNDING.equals(order.getStatus())) {
            throw new BusinessException("订单已完成支付，不能标记失败");
        }
        if (!"INIT".equals(record.getPayStatus())) throw new BusinessException("该流水已结束");
        record.setPayStatus("FAIL");
        record.setCallbackAt(LocalDateTime.now());
        payments.updateById(record);
        if (OrderStatus.PAYING.equals(order.getStatus()) || OrderStatus.PENDING.equals(order.getStatus())) {
            states.close(order);
            order.setUpdatedAt(LocalDateTime.now());
            orders.updateById(order);
        }
        return order;
    }

    @Transactional
    public Order callback(PayCallbackRequest request, String owner) {
        if (callbackSecret.isBlank() || !callbackSecret.equals(request.getSign())) {
            throw new BusinessException("回调验签失败");
        }
        Order order = orders.lock(request.getOrderNo(), owner);
        if (request.getAmount() != null && request.getAmount().compareTo(order.getPayAmount()) != 0) {
            throw new BusinessException("回调金额与订单应付金额不一致");
        }
        PaymentRecord record = payments.latest(order.getOrderNo());
        if (record == null || !record.getTradeNo().equals(request.getTradeNo())
                || !record.getChannel().equals(request.getChannel())) {
            throw new BusinessException("支付流水或渠道与订单不匹配，请刷新订单");
        }
        // 已成功或已退款的同一笔流水可安全重放，不重复通知。
        if (("SUCCESS".equals(record.getPayStatus()) || "REFUNDED".equals(record.getPayStatus()))
                && (OrderStatus.PAID.equals(order.getStatus())
                || OrderStatus.REFUNDED.equals(order.getStatus())
                || OrderStatus.REFUNDING.equals(order.getStatus()))) return order;
        if (!"INIT".equals(record.getPayStatus())) throw new BusinessException("该流水已结束");
        if (order.getExpireAt() != null && LocalDateTime.now().isAfter(order.getExpireAt())) {
            throw new BusinessException("订单已超过支付时限");
        }
        complete(order, record, false);
        return order;
    }

    private void complete(Order order, PaymentRecord record, boolean synchronous) {
        states.paySuccess(order);
        LocalDateTime now = LocalDateTime.now();
        order.setUpdatedAt(now);
        orders.updateById(order);
        record.setPayStatus("SUCCESS");
        record.setCallbackAt(now);
        payments.updateById(record);

        String amount = order.getPayAmount().toPlainString();
        if (synchronous) {
            syncNotify.sendAllSync(order.getOrderNo(), order.getUserPhone(), order.getProductName(), amount);
        } else {
            events.publishEvent(new PaymentSuccessEvent(
                    this, order.getOrderNo(), order.getUserPhone(), order.getProductName(), amount));
        }
    }
}
