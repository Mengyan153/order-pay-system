package com.privacy.orderpay;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.domain.state.ClosedState;
import com.privacy.orderpay.domain.state.OrderStateMachine;
import com.privacy.orderpay.domain.state.OrderStatus;
import com.privacy.orderpay.domain.state.PaidState;
import com.privacy.orderpay.domain.state.PayingState;
import com.privacy.orderpay.domain.state.PendingState;
import com.privacy.orderpay.domain.state.RefundedState;
import com.privacy.orderpay.domain.state.RefundingState;
import com.privacy.orderpay.entity.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderStateMachineTest {

    private OrderStateMachine machine;

    @BeforeEach
    void setUp() {
        machine = new OrderStateMachine(List.of(
                new PendingState(), new PayingState(), new PaidState(),
                new RefundingState(), new RefundedState(), new ClosedState()
        ));
    }

    @Test
    void pending_to_paying_to_paid() {
        Order order = order(OrderStatus.PENDING);
        machine.pay(order);
        assertEquals(OrderStatus.PAYING, order.getStatus());
        machine.paySuccess(order);
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void closed_cannot_pay() {
        Order order = order(OrderStatus.CLOSED);
        assertThrows(BusinessException.class, () -> machine.pay(order));
    }

    @Test
    void paid_cannot_pay_again() {
        Order order = order(OrderStatus.PAID);
        assertThrows(BusinessException.class, () -> machine.pay(order));
    }

    @Test
    void paid_to_refunding_then_confirm() {
        Order order = order(OrderStatus.PAID);
        machine.refund(order);
        assertEquals(OrderStatus.REFUNDING, order.getStatus());
        assertThrows(BusinessException.class, () -> machine.refund(order));
        machine.confirmRefund(order);
        assertEquals(OrderStatus.REFUNDED, order.getStatus());
    }

    private Order order(String status) {
        Order o = new Order();
        o.setStatus(status);
        return o;
    }
}
