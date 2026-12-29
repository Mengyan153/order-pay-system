package com.privacy.orderpay.domain.notify;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/** 退款已受理，等待渠道确认到账。 */
@Getter
public class RefundRequestedEvent extends ApplicationEvent {
    private final String orderNo;

    public RefundRequestedEvent(Object source, String orderNo) {
        super(source);
        this.orderNo = orderNo;
    }
}
