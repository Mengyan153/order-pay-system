package com.privacy.orderpay.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderRequest {
    private String productKey;
    private BigDecimal expectedPayAmount;
    private String userPhone;
    private String productName;
    private BigDecimal originalAmount;
    private Long promoRuleId;
}
