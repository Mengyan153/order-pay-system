package com.privacy.orderpay.service;

import com.privacy.orderpay.common.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 支付防重：优先 Redis 分布式锁；演示环境无 Redis 时回退进程内锁。
 * 数据库行锁始终保证最终一致性。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentMutex {
    private static final DefaultRedisScript<Long> RELEASE = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);
    private final StringRedisTemplate redis;
    private final Map<String, String> localLocks = new ConcurrentHashMap<>();

    @Value("${payment.redis-lock:true}")
    private boolean redisEnabled;

    public void acquire(String orderNo) {
        if (orderNo == null || orderNo.isBlank() || orderNo.length() > 64) throw new BusinessException("订单号无效");
        String key = "pay:lock:" + orderNo;
        String token = UUID.randomUUID().toString();
        if (redisEnabled) {
            try {
                if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, token, Duration.ofSeconds(30)))) {
                    throw new BusinessException("支付处理中，请勿重复提交");
                }
                releaseAfterCommit(() -> {
                    try {
                        redis.execute(RELEASE, List.of(key), token);
                    } catch (RuntimeException e) {
                        log.warn("支付锁释放失败，等待自动到期");
                    }
                });
                return;
            } catch (BusinessException e) {
                throw e;
            } catch (RuntimeException e) {
                log.warn("Redis 不可用，回退本地防重锁");
            }
        }
        if (localLocks.putIfAbsent(key, token) != null) {
            throw new BusinessException("支付处理中，请勿重复提交");
        }
        releaseAfterCommit(() -> localLocks.remove(key, token));
    }

    private void releaseAfterCommit(Runnable release) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            release.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                release.run();
            }
        });
    }
}
