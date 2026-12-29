package com.privacy.orderpay.domain.promo;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.PromoRule;
import com.privacy.orderpay.mapper.PromoRuleMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 促销计价引擎：按规则类型动态选择策略
 */
@Component
public class PromoEngine {

    private final PromoRuleMapper promoRuleMapper;
    private final Map<String, PromoStrategy> strategyMap;

    public PromoEngine(PromoRuleMapper promoRuleMapper, List<PromoStrategy> strategies) {
        this.promoRuleMapper = promoRuleMapper;
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(PromoStrategy::supportType, Function.identity()));
    }

    public BigDecimal calculate(BigDecimal originalAmount, Long promoRuleId) {
        if (promoRuleId == null) {
            return originalAmount;
        }
        PromoRule rule = promoRuleMapper.selectById(promoRuleId);
        return apply(originalAmount, rule);
    }

    public BigDecimal apply(BigDecimal originalAmount, PromoRule rule) {
        if (rule == null) {
            throw new BusinessException("促销规则不存在");
        }
        if (!Boolean.TRUE.equals(rule.getEnabled())) {
            throw new BusinessException("促销规则未启用");
        }
        PromoStrategy strategy = strategyMap.get(rule.getRuleType());
        if (strategy == null) {
            throw new BusinessException("不支持的促销类型: " + rule.getRuleType());
        }
        return strategy.calculate(originalAmount, rule);
    }
}
