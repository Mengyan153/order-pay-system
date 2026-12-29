package com.privacy.orderpay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.privacy.orderpay.common.PrivacyMask;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("users")
public class UserAccount {
    @TableId(type = IdType.AUTO)
    private Long id;
    @JsonSerialize(using = PrivacyMask.PhoneSerializer.class)
    private String phone;
    @JsonIgnore
    private String passwordHash;
    private String nickname;
    private LocalDateTime createdAt;
}
