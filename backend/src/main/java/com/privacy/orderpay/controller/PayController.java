package com.privacy.orderpay.controller;

import com.privacy.orderpay.aop.PrivacyAudit;
import com.privacy.orderpay.config.AdminOnly;
import com.privacy.orderpay.config.PortalAccess;
import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.dto.PayCallbackRequest;
import com.privacy.orderpay.entity.Order;
import com.privacy.orderpay.entity.PaymentRecord;
import com.privacy.orderpay.service.OrderQueryService;
import com.privacy.orderpay.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
public class PayController {
    private final PaymentService payments;
    private final OrderQueryService queries;
    private final PortalAccess access;

    @Value("${payment.mock-enabled:true}")
    private boolean mockEnabled;

    @PostMapping("/callback")
    @PrivacyAudit("支付回调")
    public ApiResponse<Order> callback(@RequestBody PayCallbackRequest request) {
        return ApiResponse.ok(payments.callback(request, null));
    }

    @PostMapping("/callback/mock-success")
    @PrivacyAudit("模拟回调成功")
    public ApiResponse<Order> mockSuccess(@RequestBody PayCallbackRequest request) {
        if (!mockEnabled) throw new BusinessException("当前环境已关闭模拟回调");
        return ApiResponse.ok(payments.mockCallback(request, access.scope()));
    }

    @PostMapping("/callback/mock-fail")
    @PrivacyAudit("模拟回调失败")
    public ApiResponse<Order> mockFail(@RequestBody PayCallbackRequest request) {
        if (!mockEnabled) throw new BusinessException("当前环境已关闭模拟回调");
        return ApiResponse.ok(payments.mockFailCallback(request, access.scope()));
    }

    @AdminOnly
    @GetMapping("/records")
    @PrivacyAudit("查询支付流水")
    public ApiResponse<List<PaymentRecord>> records() {
        return ApiResponse.ok(queries.recentPayments());
    }

    @AdminOnly
    @GetMapping("/page")
    @PrivacyAudit("查询支付流水")
    public ApiResponse<PageQuery.Result<PaymentRecord>> page(PageQuery query) {
        return ApiResponse.ok(queries.payments(query));
    }

    @GetMapping("/secret-hint")
    public ApiResponse<Map<String, String>> secretHint() {
        return ApiResponse.ok(Map.of("hint", "回调参数 sign 由服务端配置决定"));
    }
}
