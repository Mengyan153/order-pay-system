package com.privacy.orderpay.controller;

import com.privacy.orderpay.config.AdminOnly;
import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.common.PageQuery;
import com.privacy.orderpay.entity.AuditLog;
import com.privacy.orderpay.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AdminOnly
@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    /** 核心接口5：审计日志 */
    @GetMapping("/page")
    public ApiResponse<PageQuery.Result<AuditLog>> page(PageQuery query) {
        return ApiResponse.ok(auditService.page(query));
    }

    @GetMapping("/logs")
    public ApiResponse<List<AuditLog>> logs() {
        return ApiResponse.ok(auditService.listAll());
    }
}
