package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.entity.Order;

/**
 * 状态模式：订单状态接口
 */
public interface OrderState {
    String status();

    void pay(Order order);

    void paySuccess(Order order);

    void refund(Order order);

    void close(Order order);
}
