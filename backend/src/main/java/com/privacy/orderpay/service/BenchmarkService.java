package com.privacy.orderpay.service;

import com.privacy.orderpay.dto.CreateOrderRequest;
import com.privacy.orderpay.dto.PayOrderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BenchmarkService {
    private final OrderService orders;
    private final PaymentService payments;

    @Transactional
    public PaymentService.Receipt run(boolean async) {
        CreateOrderRequest create = new CreateOrderRequest();
        create.setUserPhone("13800138000");
        create.setProductName("压测商品");
        create.setOriginalAmount(new BigDecimal("199.00"));
        PayOrderRequest pay = new PayOrderRequest();
        pay.setOrderNo(orders.createOrder(create, null).getOrderNo());
        pay.setChannel("WECHAT");
        return async ? payments.payV2(pay, null) : payments.payV1(pay, null);
    }
}
