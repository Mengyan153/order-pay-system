package com.privacy.orderpay.controller;

import com.privacy.orderpay.config.AdminOnly;
import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.aop.PrivacyAudit;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.domain.notify.NotifyRetryService;
import com.privacy.orderpay.domain.notify.SmsGatewayFault;
import com.privacy.orderpay.entity.NotifyLog;
import com.privacy.orderpay.service.NotifyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AdminOnly
@RestController
@RequestMapping("/notify")
@RequiredArgsConstructor
public class NotifyController {

    private final NotifyService notifyService;
    private final NotifyRetryService notifyRetryService;
    private final SmsGatewayFault smsFault;

    @GetMapping("/page")
    public ApiResponse<PageQuery.Result<NotifyLog>> page(PageQuery query) {
        return ApiResponse.ok(notifyService.page(query));
    }

    @GetMapping("/logs")
    public ApiResponse<List<NotifyLog>> logs() {
        return ApiResponse.ok(notifyService.listAll());
    }

    /** 手动触发失败通知重试 */
    @PostMapping("/retry-failed")
    @PrivacyAudit("批量重试通知")
    public ApiResponse<Map<String, Object>> retryFailed() {
        int n = notifyRetryService.retryFailed(50);
        Map<String, Object> data = new HashMap<>();
        data.put("retriedSuccess", n);
        return ApiResponse.ok(data);
    }

    @PostMapping("/retry/{id}")
    @PrivacyAudit("重试通知")
    public ApiResponse<NotifyLog> retryOne(@PathVariable Long id) {
        return ApiResponse.ok(notifyRetryService.retryOne(id));
    }

    /** 演示：造一条失败通知，配合重试展示可用性 */
    @PostMapping("/mock-fail")
    @PrivacyAudit("模拟发送失败")
    public ApiResponse<NotifyLog> mockFail(@RequestParam String orderNo,
                                           @RequestParam(defaultValue = "SMS") String channel) {
        return ApiResponse.ok(notifyRetryService.mockFail(orderNo, channel));
    }

    @GetMapping("/sms-fault")
    public ApiResponse<Map<String, Boolean>> smsFault() {
        return ApiResponse.ok(Map.of("enabled", smsFault.enabled()));
    }

    @PostMapping("/sms-fault")
    @PrivacyAudit("切换短信网关故障开关")
    public ApiResponse<Map<String, Boolean>> smsFault(@RequestBody Map<String, Boolean> body) {
        boolean enabled = Boolean.TRUE.equals(body.get("enabled"));
        return ApiResponse.ok(Map.of("enabled", smsFault.set(enabled)));
    }
}
