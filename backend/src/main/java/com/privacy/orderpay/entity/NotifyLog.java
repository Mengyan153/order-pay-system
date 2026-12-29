package com.privacy.orderpay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notify_logs")
public class NotifyLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    /** INBOX / EMAIL / SMS */
    private String channel;
    private String content;
    /** PENDING / SUCCESS / FAIL */
    private String status;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
