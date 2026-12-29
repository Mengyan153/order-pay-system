package com.privacy.orderpay.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayCallbackRequest {
    private String orderNo;
    private String tradeNo;
    private String channel;
    /** 渠道回传金额，须与订单应付一致。 */
    private BigDecimal amount;
    /** 本地模拟网关约定的回调字段。 */
    private String sign;
}

