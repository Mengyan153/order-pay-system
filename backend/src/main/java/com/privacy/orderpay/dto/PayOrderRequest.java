package com.privacy.orderpay.dto;

import lombok.Data;

@Data
public class PayOrderRequest {
    private String orderNo;
    /** WECHAT / ALIPAY / BANK */
    private String channel;
    private String bankCardNo;
}
