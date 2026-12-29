package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class RefundedState implements OrderState {
    @Override
    public String status() {
        return OrderStatus.REFUNDED;
    }

    @Override
    public void pay(Order order) {
        throw new BusinessException("已退款订单不能支付");
    }

    @Override
    public void paySuccess(Order order) {
        throw new BusinessException("已退款订单不能支付成功");
    }

    @Override
    public void refund(Order order) {
        throw new BusinessException("订单已退款");
    }

    @Override
    public void close(Order order) {
        throw new BusinessException("已退款订单不能关闭");
    }
}
