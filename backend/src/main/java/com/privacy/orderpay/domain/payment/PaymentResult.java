package com.privacy.orderpay.domain.payment;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResult {
    private boolean success;
    private String tradeNo;
    private String channel;
    private String message;
}
