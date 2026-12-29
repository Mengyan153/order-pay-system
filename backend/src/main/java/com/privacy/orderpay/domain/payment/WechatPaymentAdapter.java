package com.privacy.orderpay.domain.payment;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 微信 Mock 支付适配器
 */
@Component
public class WechatPaymentAdapter implements PaymentAdapter {
    @Override
    public String channel() {
        return "WECHAT";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        sleep();
        return PaymentResult.builder()
                .success(true)
                .channel(channel())
                .tradeNo("WX" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase())
                .message("微信支付成功（Mock）")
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
