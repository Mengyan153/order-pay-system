package com.privacy.orderpay.controller;

import com.privacy.orderpay.config.AdminOnly;
import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.aop.PrivacyAudit;
import com.privacy.orderpay.entity.PromoRule;
import com.privacy.orderpay.service.PromoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/promo")
@RequiredArgsConstructor
public class PromoController {

    private final PromoService promoService;

    @AdminOnly
    @GetMapping("/list")
    public ApiResponse<List<PromoRule>> list() {
        return ApiResponse.ok(promoService.listAll());
    }

    @GetMapping("/enabled")
    public ApiResponse<List<PromoRule>> enabled() {
        return ApiResponse.ok(promoService.listEnabled());
    }

    @AdminOnly
    @PostMapping("/toggle/{id}")
    @PrivacyAudit("修改优惠规则")
    public ApiResponse<PromoRule> toggle(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return ApiResponse.ok(promoService.toggle(id, body.get("enabled")));
    }
}
