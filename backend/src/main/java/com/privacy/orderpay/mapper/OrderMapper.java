package com.privacy.orderpay.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.Order;

import com.privacy.orderpay.dto.OrderBreakdown;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderMapper extends BaseMapper<Order> {
    @Select("<script>SELECT status, COUNT(*) AS quantity, SUM(pay_amount) AS amount FROM orders " +
            "<if test='owner != null'>WHERE owner_hash = #{owner}</if> GROUP BY status</script>")
    List<OrderBreakdown> breakdown(@Param("owner") String owner);

    @Select("SELECT order_no FROM orders WHERE status IN ('PENDING','PAYING') " +
            "AND expire_at IS NOT NULL AND expire_at < #{now} ORDER BY id LIMIT #{limit}")
    List<String> expiredOrderNos(@Param("now") LocalDateTime now, @Param("limit") int limit);

    @Select("SELECT order_no FROM orders WHERE status = 'REFUNDING' AND updated_at < #{before} " +
            "ORDER BY id LIMIT #{limit}")
    List<String> refundingOrderNos(@Param("before") LocalDateTime before, @Param("limit") int limit);

    static LambdaQueryWrapper<Order> visible(String owner) {
        return new LambdaQueryWrapper<Order>().eq(owner != null, Order::getOwnerHash, owner);
    }

    /** 所有状态写入均先以唯一订单号加行锁，串行化支付、回调、退款和关闭。 */
    default Order lock(String orderNo, String owner) {
        if (orderNo == null || orderNo.isBlank() || orderNo.length() > 64) {
            throw new BusinessException("请输入有效的订单号");
        }
        Order order = selectOne(visible(owner).eq(Order::getOrderNo, orderNo).last("FOR UPDATE"));
        if (order == null) throw new BusinessException("订单不存在");
        return order;
    }
}
