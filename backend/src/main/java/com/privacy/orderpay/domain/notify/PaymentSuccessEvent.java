package com.privacy.orderpay.domain.notify;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 观察者模式：支付成功领域事件
 */
@Getter
public class PaymentSuccessEvent extends ApplicationEvent {
    private final String orderNo;
    private final String userPhone;
    private final String productName;
    private final String amount;

    public PaymentSuccessEvent(Object source, String orderNo, String userPhone, String productName, String amount) {
        super(source);
        this.orderNo = orderNo;
        this.userPhone = userPhone;
        this.productName = productName;
        this.amount = amount;
    }
}
