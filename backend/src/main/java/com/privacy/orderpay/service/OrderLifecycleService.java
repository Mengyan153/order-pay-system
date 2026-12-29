package com.privacy.orderpay.service;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.domain.notify.RefundRequestedEvent;
import com.privacy.orderpay.domain.payment.PaymentInitiatedEvent;
import com.privacy.orderpay.dto.PayCallbackRequest;
import com.privacy.orderpay.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;

/**
 * 订单生命周期：支付超时关单、渠道异步结算、退款确认。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderLifecycleService {
    private final OrderMapper orders;
    private final OrderService orderService;
    private final PaymentService paymentService;

    @Value("${payment.auto-settle-delay-ms:1800}")
    private long autoSettleDelayMs;

    @Value("${payment.refund-settle-delay-ms:2000}")
    private long refundSettleDelayMs;

    @Scheduled(fixedDelay = 15000, initialDelay = 20000)
    public void closeExpiredOrders() {
        for (String orderNo : orders.expiredOrderNos(LocalDateTime.now(), 50)) {
            try {
                orderService.close(orderNo, null);
                log.info("closed expired order {}", orderNo);
            } catch (BusinessException ex) {
                log.debug("skip expire {}: {}", orderNo, ex.getMessage());
            }
        }
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 10000)
    public void settlePendingRefunds() {
        LocalDateTime before = LocalDateTime.now().minusNanos(Math.max(refundSettleDelayMs, 0) * 1_000_000L);
        for (String orderNo : orders.refundingOrderNos(before, 50)) {
            try {
                orderService.confirmRefund(orderNo);
            } catch (BusinessException ex) {
                log.debug("skip refund settle {}: {}", orderNo, ex.getMessage());
            }
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void onPaymentInitiated(PaymentInitiatedEvent event) {
        if (autoSettleDelayMs < 0) return;
        sleep(autoSettleDelayMs);
        try {
            PayCallbackRequest request = new PayCallbackRequest();
            request.setOrderNo(event.getOrderNo());
            request.setTradeNo(event.getTradeNo());
            request.setChannel(event.getChannel());
            paymentService.mockCallback(request, event.getOwner());
        } catch (BusinessException ex) {
            log.info("auto settle skipped for {}: {}", event.getOrderNo(), ex.getMessage());
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void onRefundRequested(RefundRequestedEvent event) {
        if (refundSettleDelayMs < 0) return;
        sleep(refundSettleDelayMs);
        try {
            orderService.confirmRefund(event.getOrderNo());
        } catch (BusinessException ex) {
            log.info("refund settle skipped for {}: {}", event.getOrderNo(), ex.getMessage());
        }
    }

    private static void sleep(long ms) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
