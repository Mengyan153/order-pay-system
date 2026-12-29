package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class ClosedState implements OrderState {
    @Override
    public String status() {
        return OrderStatus.CLOSED;
    }

    @Override
    public void pay(Order order) {
        throw new BusinessException("已关闭订单不能再支付");
    }

    @Override
    public void paySuccess(Order order) {
        throw new BusinessException("已关闭订单不能支付成功");
    }

    @Override
    public void refund(Order order) {
        throw new BusinessException("已关闭订单不能退款");
    }

    @Override
    public void close(Order order) {
        throw new BusinessException("订单已关闭");
    }
}
