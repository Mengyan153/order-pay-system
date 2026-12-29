package com.privacy.orderpay.controller;

import com.privacy.orderpay.common.ApiResponse;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.config.AdminOnly;
import com.privacy.orderpay.config.PortalAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/session")
public class SessionController {
    private final PortalAccess access;
    @Value("${app.admin-password:}") private String password;
    @Value("${app.demo:false}") private boolean demo;

    public record State(boolean authenticated, boolean demoLogin, boolean configured) {}
    public record Login(String password) {}

    @GetMapping
    public ApiResponse<State> state() {
        return ApiResponse.ok(new State(access.signedIn(), demo && "PaySafe2026".equals(password), !password.isBlank()));
    }

    @PostMapping(value = "/login", consumes = "application/json")
    public ApiResponse<State> login(@RequestBody Login login) {
        if (password.isBlank()) throw new BusinessException("请先配置 ADMIN_PASSWORD");
        if (login.password() == null || !MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                login.password().getBytes(StandardCharsets.UTF_8))) throw new BusinessException("管理密码错误");
        access.login();
        return state();
    }

    @AdminOnly
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        access.logout();
        return ApiResponse.ok(null);
    }
}
