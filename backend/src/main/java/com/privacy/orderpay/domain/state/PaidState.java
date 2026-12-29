package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class PaidState implements OrderState {
    @Override
    public String status() {
        return OrderStatus.PAID;
    }

    @Override
    public void pay(Order order) {
        throw new BusinessException("订单已支付，不能重复支付");
    }

    @Override
    public void paySuccess(Order order) {
        throw new BusinessException("订单已支付");
    }

    @Override
    public void refund(Order order) {
        order.setStatus(OrderStatus.REFUNDING);
    }

    @Override
    public void close(Order order) {
        throw new BusinessException("已支付订单不能直接关闭，请走退款流程");
    }
}
