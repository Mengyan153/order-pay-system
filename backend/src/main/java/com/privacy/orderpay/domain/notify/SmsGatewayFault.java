package com.privacy.orderpay.domain.notify;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/** 演示用短信网关故障开关：打开后 SMS 监听器写入失败，支付主流程不受影响。 */
@Component
public class SmsGatewayFault {
    private final AtomicBoolean enabled = new AtomicBoolean(false);

    public boolean enabled() {
        return enabled.get();
    }

    public boolean set(boolean value) {
        enabled.set(value);
        return enabled.get();
    }
}
