package com.privacy.orderpay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.entity.NotifyLog;
import com.privacy.orderpay.mapper.NotifyLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotifyService {
    private final NotifyLogMapper notifyLogMapper;

    public PageQuery.Result<NotifyLog> page(PageQuery query) {
        return query.fetch(notifyLogMapper, new LambdaQueryWrapper<NotifyLog>()
                .eq(!query.status().isEmpty(), NotifyLog::getStatus, query.status())
                .and(!query.q().isEmpty(), w -> w.like(NotifyLog::getOrderNo, query.q())
                        .or().like(NotifyLog::getContent, query.q()))
                .orderByDesc(NotifyLog::getId));
    }

    public List<NotifyLog> listAll() {
        return notifyLogMapper.selectList(new LambdaQueryWrapper<NotifyLog>()
                .orderByDesc(NotifyLog::getId).last("LIMIT 100"));
    }
}
