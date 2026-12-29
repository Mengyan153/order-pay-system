package com.privacy.orderpay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.entity.AuditLog;
import com.privacy.orderpay.mapper.AuditLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditLogMapper auditLogMapper;

    public PageQuery.Result<AuditLog> page(PageQuery query) {
        return query.fetch(auditLogMapper, new LambdaQueryWrapper<AuditLog>()
                .eq(!query.status().isEmpty(), AuditLog::getResult, query.status())
                .and(!query.q().isEmpty(), w -> w.like(AuditLog::getOperator, query.q())
                        .or().like(AuditLog::getDetail, query.q()).or().like(AuditLog::getApiPath, query.q()))
                .orderByDesc(AuditLog::getId));
    }

    public List<AuditLog> listAll() {
        return auditLogMapper.selectList(new LambdaQueryWrapper<AuditLog>()
                .orderByDesc(AuditLog::getId).last("LIMIT 100"));
    }
}
