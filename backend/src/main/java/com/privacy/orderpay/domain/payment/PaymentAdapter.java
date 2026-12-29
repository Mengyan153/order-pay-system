package com.privacy.orderpay.domain.payment;

/**
 * 适配器模式：统一支付网关接口
 */
public interface PaymentAdapter {
    String channel();

    PaymentResult pay(PaymentRequest request);
}
