package com.privacy.orderpay.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class QuoteRequest {
    private BigDecimal originalAmount;
    private Long promoRuleId;
}
