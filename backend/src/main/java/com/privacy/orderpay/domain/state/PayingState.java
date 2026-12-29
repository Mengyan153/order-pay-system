package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class PayingState implements OrderState {
    @Override
    public String status() {
        return OrderStatus.PAYING;
    }

    @Override
    public void pay(Order order) {
        throw new BusinessException("订单支付处理中，请勿重复支付");
    }

    @Override
    public void paySuccess(Order order) {
        order.setStatus(OrderStatus.PAID);
    }

    @Override
    public void refund(Order order) {
        throw new BusinessException("支付中订单不能退款");
    }

    @Override
    public void close(Order order) {
        order.setStatus(OrderStatus.CLOSED);
    }
}
