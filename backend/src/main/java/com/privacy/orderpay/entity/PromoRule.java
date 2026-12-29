package com.privacy.orderpay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("promo_rules")
public class PromoRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleName;
    /** FULL_REDUCTION / DISCOUNT */
    private String ruleType;
    private BigDecimal threshold;
    private BigDecimal discountValue;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
