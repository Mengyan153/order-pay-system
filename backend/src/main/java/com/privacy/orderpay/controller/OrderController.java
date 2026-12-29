package com.privacy.orderpay.controller;

import com.privacy.orderpay.aop.PrivacyAudit;
import com.privacy.orderpay.config.AdminOnly;
import com.privacy.orderpay.config.PortalAccess;
import com.privacy.orderpay.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.domain.promo.ProductCatalog;
import com.privacy.orderpay.dto.CreateOrderRequest;
import com.privacy.orderpay.dto.PayOrderRequest;
import com.privacy.orderpay.dto.QuoteRequest;
import com.privacy.orderpay.entity.Order;
import com.privacy.orderpay.dto.OrderBreakdown;
import com.privacy.orderpay.service.BenchmarkService;
import com.privacy.orderpay.service.OrderQueryService;
import com.privacy.orderpay.service.OrderService;
import com.privacy.orderpay.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    private final PortalAccess access;
    private final OrderService orders;
    private final OrderQueryService queries;
    private final PaymentService payments;
    private final BenchmarkService benchmark;
    private final DashboardService dashboard;

    @AdminOnly
    @GetMapping("/dashboard")
    public ApiResponse<DashboardService.View> dashboard(@RequestParam(defaultValue="7") int days) {
        return ApiResponse.ok(dashboard.load(days));
    }

    @GetMapping("/catalog")
    public ApiResponse<List<ProductCatalog.Listing>> catalog() {
        return ApiResponse.ok(orders.products());
    }

    @PostMapping("/quote")
    public ApiResponse<Map<String, BigDecimal>> quote(@RequestBody QuoteRequest request) {
        BigDecimal pay = orders.quote(request.getOriginalAmount(), request.getPromoRuleId());
        return ApiResponse.ok(Map.of("originalAmount", request.getOriginalAmount(), "payAmount", pay));
    }

    @PostMapping("/create")
    @PrivacyAudit("创建订单")
    public ApiResponse<Order> create(@RequestBody CreateOrderRequest request) {
        access.requireCustomer();
        // 登录用户订单手机号强制绑定账号，避免串号
        if (access.customerSignedIn()) {
            request.setUserPhone(access.customerPhone());
        }
        return ApiResponse.ok(orders.createOrder(request, access.scope()));
    }

    @PostMapping("/pay")
    @PrivacyAudit("发起支付")
    public ApiResponse<PaymentService.Receipt> pay(@RequestBody PayOrderRequest request) {
        access.requireCustomer();
        return ApiResponse.ok(payments.pay(request, access.scope()));
    }

    @PostMapping("/pay/v1")
    @PrivacyAudit("支付 V1 同步通知")
    public ApiResponse<PaymentService.Receipt> payV1(@RequestBody PayOrderRequest request) {
        access.requireCustomer();
        return ApiResponse.ok(payments.payV1(request, access.scope()));
    }

    @PostMapping("/pay/v2")
    @PrivacyAudit("支付 V2 异步通知")
    public ApiResponse<PaymentService.Receipt> payV2(@RequestBody PayOrderRequest request) {
        access.requireCustomer();
        return ApiResponse.ok(payments.payV2(request, access.scope()));
    }

    @PostMapping("/pay/{version:v1|v2}/bench")
    public ApiResponse<PaymentService.Receipt> bench(@PathVariable String version, HttpServletRequest request) {
        if (!Set.of("127.0.0.1", "0:0:0:0:0:0:0:1", "::1").contains(request.getRemoteAddr())) {
            throw new BusinessException("仅限本机压测");
        }
        return ApiResponse.ok(benchmark.run("v2".equals(version)));
    }

    @GetMapping("/list")
    @PrivacyAudit("查询订单列表")
    public ApiResponse<List<Order>> list(@RequestParam(defaultValue = "100") int limit) {
        access.requireCustomer();
        return ApiResponse.ok(queries.recent(access.scope(), limit));
    }

    @GetMapping("/summary")
    public ApiResponse<List<OrderBreakdown>> summary() {
        access.requireCustomer();
        return ApiResponse.ok(queries.breakdown(access.scope()));
    }

    @GetMapping("/page")
    @PrivacyAudit("查询订单列表")
    public ApiResponse<PageQuery.Result<Order>> page(PageQuery query) {
        access.requireCustomer();
        return ApiResponse.ok(queries.orders(query, access.scope()));
    }

    @GetMapping("/detail/{orderNo}")
    @PrivacyAudit("查询订单详情")
    public ApiResponse<OrderQueryService.Detail> detail(@PathVariable String orderNo) {
        access.requireCustomer();
        return ApiResponse.ok(queries.detail(orderNo, access.scope()));
    }

    @PostMapping("/refund/{orderNo}")
    @PrivacyAudit("申请退款")
    public ApiResponse<Order> refund(@PathVariable String orderNo) {
        access.requireCustomer();
        return ApiResponse.ok(orders.refund(orderNo, access.scope()));
    }

    @PostMapping("/close/{orderNo}")
    @PrivacyAudit("关闭订单")
    public ApiResponse<Order> close(@PathVariable String orderNo) {
        access.requireCustomer();
        return ApiResponse.ok(orders.close(orderNo, access.scope()));
    }

    @GetMapping("/channels")
    public ApiResponse<Set<String>> channels() {
        return ApiResponse.ok(payments.channels());
    }
}
