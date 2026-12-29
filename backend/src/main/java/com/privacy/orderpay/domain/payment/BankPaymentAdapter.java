package com.privacy.orderpay.domain.payment;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 银行卡 Mock 支付适配器
 */
@Component
public class BankPaymentAdapter implements PaymentAdapter {
    @Override
    public String channel() {
        return "BANK";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        sleep();
        return PaymentResult.builder()
                .success(true)
                .channel(channel())
                .tradeNo("BANK" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase())
                .message("银行卡支付成功（Mock）")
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
