package com.privacy.orderpay;

import com.privacy.orderpay.domain.promo.DiscountStrategy;
import com.privacy.orderpay.domain.promo.FullReductionStrategy;
import com.privacy.orderpay.entity.PromoRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PromoStrategyTest {

    @Test
    void fullReduction_whenReachThreshold() {
        PromoRule rule = new PromoRule();
        rule.setThreshold(new BigDecimal("100"));
        rule.setDiscountValue(new BigDecimal("20"));
        BigDecimal result = new FullReductionStrategy().calculate(new BigDecimal("199"), rule);
        assertEquals(new BigDecimal("179"), result);
    }

    @Test
    void fullReduction_whenBelowThreshold_keepOriginal() {
        PromoRule rule = new PromoRule();
        rule.setThreshold(new BigDecimal("200"));
        rule.setDiscountValue(new BigDecimal("50"));
        BigDecimal result = new FullReductionStrategy().calculate(new BigDecimal("199"), rule);
        assertEquals(new BigDecimal("199"), result);
    }

    @Test
    void discount_nineFold() {
        PromoRule rule = new PromoRule();
        rule.setDiscountValue(new BigDecimal("0.90"));
        BigDecimal result = new DiscountStrategy().calculate(new BigDecimal("100"), rule);
        assertEquals(new BigDecimal("90.00"), result);
    }
}
