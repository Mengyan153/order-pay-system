package com.privacy.orderpay.service;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.dto.OrderBreakdown;
import com.privacy.orderpay.entity.Order;
import com.privacy.orderpay.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final JdbcTemplate db;
    private final OrderMapper orders;

    public record Day(LocalDate day, long quantity, BigDecimal paid) {}
    public record View(LocalDate start, List<Day> trend, List<OrderBreakdown> summary,
                       int failed, List<Order> recent) {}

    @Transactional(readOnly = true)
    public View load(int days) {
        if (days != 7 && days != 30) throw new BusinessException("请选择近 7 天或 30 天");
        var start = LocalDate.now().minusDays(days - 1L);
        var trend = db.query("""
                SELECT CAST(created_at AS DATE) AS dt, COUNT(*),
                       SUM(CASE WHEN status = 'PAID' THEN pay_amount ELSE 0 END)
                FROM orders WHERE created_at >= ? AND created_at < ?
                GROUP BY CAST(created_at AS DATE) ORDER BY dt
                """, (rs, n) -> new Day(rs.getDate(1).toLocalDate(), rs.getLong(2), rs.getBigDecimal(3)),
                start.atStartOfDay(), start.plusDays(days).atStartOfDay());
        int failed = db.queryForObject("SELECT COUNT(*) FROM notify_logs WHERE status='FAIL'", Integer.class);
        var recent = orders.selectList(OrderMapper.visible(null).orderByDesc(Order::getId).last("LIMIT 5"));
        return new View(start, trend, orders.breakdown(null), failed, recent);
    }
}
