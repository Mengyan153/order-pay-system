package com.privacy.orderpay.domain.payment;

import com.privacy.orderpay.common.BusinessException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工厂方法：按渠道创建对应支付适配器
 */
@Component
public class PaymentFactory {

    private final Map<String, PaymentAdapter> adapterMap;

    public PaymentFactory(List<PaymentAdapter> adapters) {
        this.adapterMap = adapters.stream()
                .collect(Collectors.toMap(PaymentAdapter::channel, Function.identity()));
    }

    public PaymentAdapter getAdapter(String channel) {
        PaymentAdapter adapter = adapterMap.get(channel);
        if (adapter == null) {
            throw new BusinessException("不支持的支付渠道: " + channel + "，可选 " + String.join("/", adapterMap.keySet()));
        }
        return adapter;
    }

    /** 已注册渠道列表（供前端与文档展示） */
    public java.util.Set<String> supportedChannels() {
        return adapterMap.keySet();
    }
}

