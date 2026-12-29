package com.privacy.orderpay.domain.payment;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 数字人民币 Mock 适配器 —— 可修改性质量属性演示：
 * 新增渠道只需新增本类并注册到 Spring，工厂自动发现，无需改订单核心代码。
 */
@Component
public class DigitalRmbPaymentAdapter implements PaymentAdapter {
    @Override
    public String channel() {
        return "DCEP";
    }

    @Override
    public PaymentResult pay(PaymentRequest request) {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return PaymentResult.builder()
                .success(true)
                .channel(channel())
                .tradeNo("DCEP" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase())
                .message("数字人民币支付成功（Mock）")
                .build();
    }
}
