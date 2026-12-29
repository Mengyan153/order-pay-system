package com.privacy.orderpay.domain.notify;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.NotifyLog;
import com.privacy.orderpay.mapper.NotifyLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotifyRetryService {
    private static final int MAX_RETRY = 3;
    private static final Set<String> CHANNELS = Set.of("SMS", "EMAIL", "INBOX");
    private final NotifyLogMapper logs;

    @Scheduled(fixedDelay = 15000, initialDelay = 15000)
    public void scheduledRetry() {
        retry(20, true);
    }

    public int retryFailed(int limit) {
        return retry(limit, false);
    }

    private int retry(int limit, boolean scheduled) {
        var query = new LambdaQueryWrapper<NotifyLog>().eq(NotifyLog::getStatus, "FAIL")
                .lt(NotifyLog::getRetryCount, MAX_RETRY);
        // 定时任务只读取退避已到期的记录，手工触发可立即执行。
        if (scheduled) {
            LocalDateTime now = LocalDateTime.now();
            query.and(group -> {
                for (int i = 0; i < MAX_RETRY; i++) {
                    int count = i;
                    group.or(w -> w.eq(NotifyLog::getRetryCount, count)
                            .le(NotifyLog::getUpdatedAt, now.minusSeconds(15L << count)));
                }
            });
        }
        var batch = logs.selectList(query.orderByAsc(NotifyLog::getId)
                .last("LIMIT " + Math.max(1, Math.min(50, limit))));
        return (int) batch.stream().filter(this::retryMock).count();
    }

    public NotifyLog retryOne(Long id) {
        NotifyLog item = logs.selectById(id);
        if (item == null) throw new BusinessException("通知记录不存在");
        if (!"FAIL".equals(item.getStatus())) throw new BusinessException("仅失败状态可重试");
        if (item.getRetryCount() >= MAX_RETRY) throw new BusinessException("已达最大重试次数");
        if (!retryMock(item)) throw new BusinessException("记录已更新，请刷新");
        return logs.selectById(id);
    }

    public NotifyLog mockFail(String orderNo, String channel) {
        if (orderNo.isBlank() || orderNo.length() > 64 || !CHANNELS.contains(channel)) {
            throw new BusinessException("请检查订单号与通知渠道");
        }
        NotifyLog item = new NotifyLog();
        item.setOrderNo(orderNo);
        item.setChannel(channel);
        item.setContent("【模拟失败】外部网关超时");
        item.setStatus("FAIL");
        item.setRetryCount(0);
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(item.getCreatedAt());
        logs.insert(item);
        return item;
    }

    /** 模拟网关重发成功。定时和手动重试竞态下仅一次能更新记录。 */
    private boolean retryMock(NotifyLog item) {
        return logs.update(null, new LambdaUpdateWrapper<NotifyLog>()
                .eq(NotifyLog::getId, item.getId()).eq(NotifyLog::getStatus, "FAIL")
                .eq(NotifyLog::getRetryCount, item.getRetryCount())
                .set(NotifyLog::getRetryCount, item.getRetryCount() + 1)
                .set(NotifyLog::getUpdatedAt, LocalDateTime.now())
                .set(NotifyLog::getStatus, "SUCCESS")) == 1;
    }
}
