package com.privacy.orderpay.domain.payment;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/** 支付已发起，等待渠道确认；由模拟网关在提交后异步结算。 */
@Getter
public class PaymentInitiatedEvent extends ApplicationEvent {
    private final String orderNo;
    private final String tradeNo;
    private final String channel;
    private final String owner;

    public PaymentInitiatedEvent(Object source, String orderNo, String tradeNo, String channel, String owner) {
        super(source);
        this.orderNo = orderNo;
        this.tradeNo = tradeNo;
        this.channel = channel;
        this.owner = owner;
    }
}
