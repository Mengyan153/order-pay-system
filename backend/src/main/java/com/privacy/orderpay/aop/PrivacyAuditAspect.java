package com.privacy.orderpay.aop;

import com.privacy.orderpay.config.PortalAccess;
import com.privacy.orderpay.entity.AuditLog;
import com.privacy.orderpay.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PrivacyAuditAspect {
    private final PortalAccess access;
    private final AuditLogMapper auditLogMapper;

    @Around("@annotation(privacyAudit)")
    public Object around(ProceedingJoinPoint point, PrivacyAudit privacyAudit) throws Throwable {
        boolean success = false;
        try {
            Object response = point.proceed();
            success = true;
            return response;
        } finally {
            try {
                record(point, privacyAudit, success);
            } catch (Exception e) {
                log.warn("审计写入失败，异常类型 {}", e.getClass().getSimpleName());
            }
        }
    }

    private void record(ProceedingJoinPoint point, PrivacyAudit annotation, boolean success) {
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attrs == null ? null : attrs.getRequest();
        String operator = request == null ? "system" : access.operator();
        AuditLog entry = new AuditLog();
        entry.setOperator(operator == null || operator.isBlank() ? "anonymous" : limit(operator, 64));
        entry.setApiPath(request == null ? point.getSignature().getName() : limit(request.getRequestURI(), 256));
        entry.setClientIp(request == null ? "unknown" : request.getRemoteAddr());
        entry.setResult(success ? "SUCCESS" : "FAIL");
        entry.setDetail(annotation.value());
        entry.setCreatedAt(LocalDateTime.now());
        auditLogMapper.insert(entry);
    }

    private static String limit(String value, int max) {
        return value.substring(0, Math.min(value.length(), max));
    }
}
