package com.privacy.orderpay.domain.promo;

import com.privacy.orderpay.entity.PromoRule;

import java.math.BigDecimal;

/**
 * 策略模式：促销计价策略接口
 */
public interface PromoStrategy {
    String supportType();

    BigDecimal calculate(BigDecimal originalAmount, PromoRule rule);
}
