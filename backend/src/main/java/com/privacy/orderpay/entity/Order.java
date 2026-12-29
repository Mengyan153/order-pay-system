package com.privacy.orderpay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.privacy.orderpay.common.PrivacyMask;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    @JsonSerialize(using = PrivacyMask.PhoneSerializer.class)
    private String userPhone;
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String ownerHash;
    private String productName;
    private BigDecimal originalAmount;
    private BigDecimal payAmount;
    private Long promoRuleId;
    /** 下单时优惠名称快照，规则后续变更不影响历史订单展示 */
    private String promoName;
    /** PENDING / PAYING / PAID / REFUNDING / REFUNDED / CLOSED */
    private String status;
    /** 支付截止时间，超时由调度任务自动关单 */
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
