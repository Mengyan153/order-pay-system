package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class RefundingState implements OrderState {
    @Override
    public String status() {
        return OrderStatus.REFUNDING;
    }

    @Override
    public void pay(Order order) {
        throw new BusinessException("退款中订单不能支付");
    }

    @Override
    public void paySuccess(Order order) {
        throw new BusinessException("退款中订单不能再次支付成功");
    }

    @Override
    public void refund(Order order) {
        throw new BusinessException("退款处理中，请稍候");
    }

    @Override
    public void close(Order order) {
        throw new BusinessException("退款中订单不能关闭");
    }
}
