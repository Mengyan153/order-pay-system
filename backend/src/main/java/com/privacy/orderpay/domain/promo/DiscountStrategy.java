package com.privacy.orderpay.domain.promo;

import com.privacy.orderpay.entity.PromoRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 策略模式实现：折扣
 */
@Component
public class DiscountStrategy implements PromoStrategy {

    @Override
    public String supportType() {
        return "DISCOUNT";
    }

    @Override
    public BigDecimal calculate(BigDecimal originalAmount, PromoRule rule) {
        return originalAmount.multiply(rule.getDiscountValue()).setScale(2, RoundingMode.HALF_UP);
    }
}
