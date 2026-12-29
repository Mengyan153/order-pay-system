package com.privacy.orderpay.service;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.domain.notify.RefundRequestedEvent;
import com.privacy.orderpay.domain.notify.RefundSuccessEvent;
import com.privacy.orderpay.domain.promo.ProductCatalog;
import com.privacy.orderpay.domain.promo.PromoEngine;
import com.privacy.orderpay.domain.state.OrderStateMachine;
import com.privacy.orderpay.domain.state.OrderStatus;
import com.privacy.orderpay.dto.CreateOrderRequest;
import com.privacy.orderpay.entity.Order;
import com.privacy.orderpay.entity.PromoRule;
import com.privacy.orderpay.mapper.OrderMapper;
import com.privacy.orderpay.mapper.PaymentRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final OrderMapper orders;
    private final PaymentRecordMapper payments;
    private final PromoEngine promoEngine;
    private final PromoService promoService;
    private final ProductCatalog catalog;
    private final OrderStateMachine stateMachine;
    private final ApplicationEventPublisher events;

    @Value("${payment.pay-window-minutes:30}")
    private long payWindowMinutes;

    public List<ProductCatalog.Listing> products() {
        return catalog.listings(promoService.listEnabled());
    }

    public BigDecimal quote(BigDecimal amount, Long ruleId) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2 || amount.precision() - amount.scale() > 10) {
            throw new BusinessException("原价必须大于 0，最多 10 位整数和 2 位小数");
        }
        return promoEngine.calculate(amount, ruleId);
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request, String owner) {
        if (request.getUserPhone() == null || !request.getUserPhone().matches("1[3-9][0-9]{9}")) {
            throw new BusinessException("请输入正确的 11 位手机号");
        }
        String name = request.getProductName();
        BigDecimal price = request.getOriginalAmount();
        if (request.getProductKey() != null) {
            var product = catalog.find(request.getProductKey());
            name = product.name();
            price = product.price();
        }
        if (name == null || name.isBlank() || name.length() > 128) {
            throw new BusinessException("商品名称长度应为 1 至 128 个字符");
        }
        BigDecimal pay = quote(price, request.getPromoRuleId());
        if (request.getExpectedPayAmount() != null && request.getExpectedPayAmount().compareTo(pay) != 0) {
            throw new BusinessException("价格已变更，请刷新并确认最新金额");
        }
        String promoName = null;
        if (request.getPromoRuleId() != null) {
            PromoRule rule = promoService.requireEnabled(request.getPromoRuleId());
            promoName = rule.getRuleName();
        }
        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setOrderNo("O" + now.format(TIME) + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setOwnerHash(owner);
        order.setUserPhone(request.getUserPhone());
        order.setProductName(name.strip());
        order.setOriginalAmount(price);
        order.setPayAmount(pay);
        order.setPromoRuleId(request.getPromoRuleId());
        order.setPromoName(promoName);
        order.setStatus(OrderStatus.PENDING);
        order.setExpireAt(now.plusMinutes(Math.max(payWindowMinutes, 1)));
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        orders.insert(order);
        return order;
    }

    /** 申请退款：PAID → REFUNDING，由渠道确认后再变为 REFUNDED。 */
    @Transactional
    public Order refund(String orderNo, String owner) {
        Order order = orders.lock(orderNo, owner);
        stateMachine.refund(order);
        order.setUpdatedAt(LocalDateTime.now());
        orders.updateById(order);
        events.publishEvent(new RefundRequestedEvent(this, order.getOrderNo()));
        return order;
    }

    /** 渠道确认退款到账：REFUNDING → REFUNDED，并更新支付流水。 */
    @Transactional
    public Order confirmRefund(String orderNo) {
        Order order = orders.lock(orderNo, null);
        if (OrderStatus.REFUNDED.equals(order.getStatus())) return order;
        stateMachine.confirmRefund(order);
        order.setUpdatedAt(LocalDateTime.now());
        orders.updateById(order);
        var record = payments.latest(orderNo);
        if (record != null && "SUCCESS".equals(record.getPayStatus())) {
            record.setPayStatus("REFUNDED");
            payments.updateById(record);
        }
        events.publishEvent(new RefundSuccessEvent(
                this, order.getOrderNo(), order.getUserPhone(), order.getPayAmount().toPlainString()));
        return order;
    }

    @Transactional
    public Order close(String orderNo, String owner) {
        Order order = orders.lock(orderNo, owner);
        boolean paying = OrderStatus.PAYING.equals(order.getStatus());
        stateMachine.close(order);
        order.setUpdatedAt(LocalDateTime.now());
        orders.updateById(order);
        if (paying) {
            var record = payments.latest(orderNo);
            if (record != null && "INIT".equals(record.getPayStatus())) {
                record.setPayStatus("CLOSED");
                payments.updateById(record);
            }
        }
        return order;
    }
}
