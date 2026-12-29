package com.privacy.orderpay.domain.state;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 订单状态机：根据当前状态委托到对应状态对象
 */
@Component
public class OrderStateMachine {

    private final Map<String, OrderState> stateMap;

    public OrderStateMachine(List<OrderState> states) {
        this.stateMap = states.stream()
                .collect(Collectors.toMap(OrderState::status, Function.identity()));
    }

    private OrderState of(Order order) {
        OrderState state = stateMap.get(order.getStatus());
        if (state == null) {
            throw new BusinessException("未知订单状态: " + order.getStatus());
        }
        return state;
    }

    public void pay(Order order) {
        of(order).pay(order);
    }

    public void paySuccess(Order order) {
        of(order).paySuccess(order);
    }

    public void refund(Order order) {
        of(order).refund(order);
    }

    /** 渠道确认退款到账：仅 REFUNDING → REFUNDED */
    public void confirmRefund(Order order) {
        if (!OrderStatus.REFUNDING.equals(order.getStatus())) {
            throw new BusinessException("当前状态不可确认退款");
        }
        order.setStatus(OrderStatus.REFUNDED);
    }

    public void close(Order order) {
        of(order).close(order);
    }
}
