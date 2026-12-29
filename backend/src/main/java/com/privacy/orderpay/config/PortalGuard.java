package com.privacy.orderpay.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.privacy.orderpay.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class PortalGuard implements HandlerInterceptor {
    private final PortalAccess access;
    private final ObjectMapper mapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod method) || "OPTIONS".equals(request.getMethod())) return true;
        response.setHeader("Cache-Control", "no-store");
        boolean restricted = method.hasMethodAnnotation(AdminOnly.class)
                || method.getBeanType().isAnnotationPresent(AdminOnly.class)
                || "admin".equals(request.getHeader("X-Portal"));
        if (!restricted || access.admin()) return true;
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(response.getWriter(), ApiResponse.fail("请先登录管理端"));
        return false;
    }
}
