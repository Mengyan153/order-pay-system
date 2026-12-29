package com.privacy.orderpay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.PromoRule;
import com.privacy.orderpay.mapper.PromoRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PromoService {

    private final PromoRuleMapper promoRuleMapper;

    public List<PromoRule> listAll() {
        return promoRuleMapper.selectList(new LambdaQueryWrapper<PromoRule>().orderByAsc(PromoRule::getId));
    }

    public List<PromoRule> listEnabled() {
        return promoRuleMapper.selectList(new LambdaQueryWrapper<PromoRule>()
                .eq(PromoRule::getEnabled, true)
                .orderByAsc(PromoRule::getId));
    }

    public PromoRule requireEnabled(Long id) {
        PromoRule rule = promoRuleMapper.selectById(id);
        if (rule == null || !Boolean.TRUE.equals(rule.getEnabled())) {
            throw new BusinessException("优惠规则不可用，请重新选择");
        }
        return rule;
    }

    public PromoRule toggle(Long id, Boolean enabled) {
        if (enabled == null) throw new BusinessException("请指定规则启用状态");
        PromoRule rule = promoRuleMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException("规则不存在");
        }
        rule.setEnabled(enabled);
        promoRuleMapper.updateById(rule);
        return rule;
    }
}
