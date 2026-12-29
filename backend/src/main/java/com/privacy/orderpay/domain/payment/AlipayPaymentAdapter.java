package com.privacy.orderpay.domain.payment;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 支付宝 Mock 支付适配器
 */
@Component
public class AlipayPaymentAdapter implements PaymentAdapter {
    @Override
    public String channel() {
        return "ALIPAY";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        sleep();
        return PaymentResult.builder()
                .success(true)
                .channel(channel())
                .tradeNo("ALI" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase())
                .message("支付宝支付成功（Mock）")
                .build();
    }

    private void sleep() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
