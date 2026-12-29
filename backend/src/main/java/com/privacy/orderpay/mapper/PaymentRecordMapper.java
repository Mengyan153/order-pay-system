package com.privacy.orderpay.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.privacy.orderpay.entity.PaymentRecord;

public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
    default PaymentRecord latest(String orderNo) {
        return selectOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderNo, orderNo)
                .orderByDesc(PaymentRecord::getId).last("LIMIT 1"));
    }
}
