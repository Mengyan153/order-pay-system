package com.privacy.orderpay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.dto.OrderBreakdown;
import com.privacy.orderpay.entity.Order;
import com.privacy.orderpay.entity.PaymentRecord;
import com.privacy.orderpay.mapper.OrderMapper;
import com.privacy.orderpay.mapper.PaymentRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderQueryService {
    private final OrderMapper orders;
    private final PaymentRecordMapper payments;

    public PageQuery.Result<Order> orders(PageQuery query, String owner) {
        return query.fetch(orders, OrderMapper.visible(owner)
                .eq(!query.status().isEmpty(), Order::getStatus, query.status())
                .and(!query.q().isEmpty(), q -> q.like(Order::getOrderNo, query.q())
                        .or().like(Order::getProductName, query.q()))
                .orderByDesc(Order::getId));
    }

    public List<OrderBreakdown> breakdown(String owner) {
        return orders.breakdown(owner);
    }

    public List<Order> recent(String owner, int limit) {
        if (limit < 1 || limit > 100) throw new BusinessException("记录数量应为 1 至 100");
        return orders.selectList(OrderMapper.visible(owner).orderByDesc(Order::getId).last("LIMIT " + limit));
    }

    public PageQuery.Result<PaymentRecord> payments(PageQuery query) {
        return query.fetch(payments, new LambdaQueryWrapper<PaymentRecord>()
                .eq(!query.status().isEmpty(), PaymentRecord::getPayStatus, query.status())
                .and(!query.q().isEmpty(), q -> q.like(PaymentRecord::getOrderNo, query.q())
                        .or().like(PaymentRecord::getTradeNo, query.q()))
                .orderByDesc(PaymentRecord::getId));
    }

    public List<PaymentRecord> recentPayments() {
        return payments.selectList(new LambdaQueryWrapper<PaymentRecord>()
                .orderByDesc(PaymentRecord::getId).last("LIMIT 100"));
    }

    public record Detail(@JsonUnwrapped Order order, String tradeNo, String channel,
                         String payStatus, LocalDateTime callbackAt) {}

    @Transactional(readOnly = true)
    public Detail detail(String orderNo, String owner) {
        Order order = orders.selectOne(OrderMapper.visible(owner).eq(Order::getOrderNo, orderNo));
        if (order == null) throw new BusinessException("未找到订单，请核对订单号");
        PaymentRecord payment = payments.latest(orderNo);
        return payment == null ? new Detail(order, null, null, null, null)
                : new Detail(order, payment.getTradeNo(), payment.getChannel(),
                        payment.getPayStatus(), payment.getCallbackAt());
    }
}
