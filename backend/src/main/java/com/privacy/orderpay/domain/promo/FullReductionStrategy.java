package com.privacy.orderpay.domain.promo;

import com.privacy.orderpay.entity.PromoRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 策略模式实现：满减
 */
@Component
public class FullReductionStrategy implements PromoStrategy {

    @Override
    public String supportType() {
        return "FULL_REDUCTION";
    }

    @Override
    public BigDecimal calculate(BigDecimal originalAmount, PromoRule rule) {
        if (rule.getThreshold() != null && originalAmount.compareTo(rule.getThreshold()) >= 0) {
            BigDecimal result = originalAmount.subtract(rule.getDiscountValue());
            return result.max(BigDecimal.ZERO);
        }
        return originalAmount;
    }
}
