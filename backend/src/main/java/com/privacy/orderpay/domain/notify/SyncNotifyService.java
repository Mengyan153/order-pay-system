package com.privacy.orderpay.domain.notify;

import com.privacy.orderpay.entity.NotifyLog;
import com.privacy.orderpay.mapper.NotifyLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * V1 专用：同步通知（故意阻塞，用于对比压测）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SyncNotifyService {

    private final NotifyLogMapper notifyLogMapper;

    public void sendAllSync(String orderNo, String userPhone, String productName, String amount) {
        sendOne(orderNo, "INBOX", "【站内信-同步】订单 " + orderNo + " 支付成功，商品：" + productName);
        sendOne(orderNo, "EMAIL", "【邮件-同步】订单 " + orderNo + " 已支付，实付 " + amount + " 元");
        sendOne(orderNo, "SMS", "【短信-同步】订单 " + orderNo + " 支付成功，金额 " + amount + " 元");
    }

    private void sendOne(String orderNo, String channel, String content) {
        NotifyLog notifyLog = new NotifyLog();
        notifyLog.setOrderNo(orderNo);
        notifyLog.setChannel(channel);
        notifyLog.setContent(content);
        notifyLog.setStatus("PENDING");
        notifyLog.setRetryCount(0);
        notifyLog.setCreatedAt(LocalDateTime.now());
        notifyLog.setUpdatedAt(LocalDateTime.now());
        notifyLogMapper.insert(notifyLog);
        try {
            // 故意模拟每次通知耗时 300ms
            Thread.sleep(300);
            notifyLog.setStatus("SUCCESS");
            notifyLog.setUpdatedAt(LocalDateTime.now());
            notifyLogMapper.updateById(notifyLog);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            notifyLog.setStatus("FAIL");
            notifyLog.setRetryCount(1);
            notifyLog.setUpdatedAt(LocalDateTime.now());
            notifyLogMapper.updateById(notifyLog);
        }
    }
}
