package com.privacy.orderpay.controller;

import com.privacy.orderpay.aop.PrivacyAudit;
import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.config.PortalAccess;
import com.privacy.orderpay.dto.AuthRequest;
import com.privacy.orderpay.service.UserAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final UserAuthService auth;
    private final PortalAccess access;

    @GetMapping("/me")
    public ApiResponse<UserAuthService.Profile> me() {
        Long id = access.customerId();
        if (id == null) return ApiResponse.ok(auth.profile(null));
        return ApiResponse.ok(auth.profile(auth.require(id)));
    }

    @PostMapping("/register")
    @PrivacyAudit("用户注册")
    public ApiResponse<UserAuthService.Profile> register(@RequestBody AuthRequest request) {
        var user = auth.register(request);
        access.loginCustomer(user.getId(), user.getPhone());
        return ApiResponse.ok(auth.profile(user));
    }

    @PostMapping("/login")
    @PrivacyAudit("用户登录")
    public ApiResponse<UserAuthService.Profile> login(@RequestBody AuthRequest request) {
        var user = auth.login(request);
        access.loginCustomer(user.getId(), user.getPhone());
        return ApiResponse.ok(auth.profile(user));
    }

    @PostMapping("/logout")
    @PrivacyAudit("用户退出")
    public ApiResponse<Void> logout() {
        access.logoutCustomer();
        return ApiResponse.ok(null);
    }
}
