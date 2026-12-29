package com.privacy.orderpay.domain.notify;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RefundSuccessEvent extends ApplicationEvent {
    private final String orderNo;
    private final String userPhone;
    private final String amount;

    public RefundSuccessEvent(Object source, String orderNo, String userPhone, String amount) {
        super(source);
        this.orderNo = orderNo;
        this.userPhone = userPhone;
        this.amount = amount;
    }
}
