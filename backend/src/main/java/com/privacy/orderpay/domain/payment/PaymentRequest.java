package com.privacy.orderpay.domain.payment;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PaymentRequest {
    private String orderNo;
    private BigDecimal amount;
    private String bankCardNo;
}
