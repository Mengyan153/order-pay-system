package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class PendingState implements OrderState {
    @Override
    public String status() {
        return OrderStatus.PENDING;
    }

    @Override
    public void pay(Order order) {
        order.setStatus(OrderStatus.PAYING);
    }

    @Override
    public void paySuccess(Order order) {
        throw new BusinessException("待支付订单需先发起支付");
    }

    @Override
    public void refund(Order order) {
        throw new BusinessException("待支付订单不能退款");
    }

    @Override
    public void close(Order order) {
        order.setStatus(OrderStatus.CLOSED);
    }
}
