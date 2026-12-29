package com.privacy.orderpay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.privacy.orderpay.common.PrivacyMask;

import java.time.LocalDateTime;

@Data
@TableName("payment_records")
public class PaymentRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String tradeNo;
    private String orderNo;
    /** WECHAT / ALIPAY / BANK */
    private String channel;
    @JsonSerialize(using = PrivacyMask.CardSerializer.class)
    private String bankCardNo;
    /** INIT / SUCCESS / FAIL */
    private String payStatus;
    private LocalDateTime callbackAt;
    private LocalDateTime createdAt;
}
