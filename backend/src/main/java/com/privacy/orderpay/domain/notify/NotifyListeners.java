package com.privacy.orderpay.domain.notify;

import com.privacy.orderpay.entity.NotifyLog;
import com.privacy.orderpay.mapper.NotifyLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 观察者模式：三个异步通知监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotifyListeners {

    private final NotifyLogMapper notifyLogMapper;
    private final SmsGatewayFault smsFault;

    @Async
    @TransactionalEventListener
    public void onInbox(PaymentSuccessEvent event) {
        saveAndSend(event.getOrderNo(), "INBOX",
                "【站内信】订单 " + event.getOrderNo() + " 支付成功，商品：" + event.getProductName() + "，金额：" + event.getAmount(), false);
    }

    @Async
    @TransactionalEventListener
    public void onEmail(PaymentSuccessEvent event) {
        saveAndSend(event.getOrderNo(), "EMAIL",
                "【邮件】尊敬的用户，您的订单 " + event.getOrderNo() + " 已支付成功，实付 " + event.getAmount() + " 元。", false);
    }

    @Async
    @TransactionalEventListener
    public void onSms(PaymentSuccessEvent event) {
        saveAndSend(event.getOrderNo(), "SMS",
                "【短信】您尾号" + maskPhone(event.getUserPhone()) + "的订单" + event.getOrderNo() + "支付成功，金额" + event.getAmount() + "元。",
                smsFault.enabled());
    }

    @Async
    @TransactionalEventListener
    public void onRefundInbox(RefundSuccessEvent event) {
        saveAndSend(event.getOrderNo(), "INBOX",
                "【站内信】订单 " + event.getOrderNo() + " 已退款成功，退款金额：" + event.getAmount(), false);
    }

    @Async
    @TransactionalEventListener
    public void onRefundSms(RefundSuccessEvent event) {
        saveAndSend(event.getOrderNo(), "SMS",
                "【短信】您尾号" + maskPhone(event.getUserPhone()) + "的订单" + event.getOrderNo() + "已退款" + event.getAmount() + "元。",
                smsFault.enabled());
    }

    private void saveAndSend(String orderNo, String channel, String content, boolean forceFail) {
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
            // 异步模拟外部网关：短暂耗时，不阻塞支付主流程
            Thread.sleep(50);
            if (forceFail) throw new IllegalStateException("短信网关故障（演示开关已开启）");
            notifyLog.setStatus("SUCCESS");
            notifyLog.setUpdatedAt(LocalDateTime.now());
            notifyLogMapper.updateById(notifyLog);
            log.debug("异步通知成功 channel={} orderNo={}", channel, orderNo);
        } catch (Exception e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            notifyLog.setStatus("FAIL");
            notifyLog.setUpdatedAt(LocalDateTime.now());
            notifyLogMapper.updateById(notifyLog);
            log.warn("异步通知失败 channel={} orderNo={} err={}", channel, orderNo, e.getMessage());
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "****";
        }
        return phone.substring(phone.length() - 4);
    }
}
