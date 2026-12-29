package com.privacy.orderpay.config;

import com.privacy.orderpay.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
@RequestScope
@RequiredArgsConstructor
public class PortalAccess {
    private final HttpServletRequest request;
    static final String ADMIN = "paysafe.admin";
    static final String USER_ID = "paysafe.userId";
    static final String USER_PHONE = "paysafe.userPhone";

    public boolean signedIn() {
        var session = request.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute(ADMIN));
    }

    public void login() {
        var session = request.getSession();
        request.changeSessionId();
        session.setAttribute(ADMIN, true);
        session.removeAttribute(USER_ID);
        session.removeAttribute(USER_PHONE);
    }

    public void logout() {
        var session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    public Long customerId() {
        var session = request.getSession(false);
        if (session == null) return null;
        Object id = session.getAttribute(USER_ID);
        return id instanceof Long value ? value : null;
    }

    public String customerPhone() {
        var session = request.getSession(false);
        if (session == null) return null;
        Object phone = session.getAttribute(USER_PHONE);
        return phone instanceof String value ? value : null;
    }

    public boolean customerSignedIn() {
        return customerId() != null;
    }

    public void loginCustomer(Long userId, String phone) {
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute(USER_ID, userId);
        session.setAttribute(USER_PHONE, phone);
        session.removeAttribute(ADMIN);
    }

    public void logoutCustomer() {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    public boolean admin() {
        return "admin".equals(request.getHeader("X-Portal")) && signedIn();
    }

    /** 已登录客户或管理员才可做交易写入；游客仅可浏览商品。 */
    public void requireCustomer() {
        if (admin() || customerSignedIn()) return;
        throw new BusinessException("请先注册并登录后再下单");
    }

    // Only the digest is persisted. Null scope means unrestricted administrator access.
    public String scope() {
        if (admin()) return null;
        Long userId = customerId();
        if (userId != null) return digest("user:" + userId);
        String key = request.getHeader("X-Client-Key");
        if (key == null || !key.matches("[a-f0-9]{64}")) throw new BusinessException("请先登录，或刷新页面后重试");
        return digest(key);
    }

    public String operator() {
        if (admin()) return "admin";
        Long userId = customerId();
        if (userId != null) {
            String phone = customerPhone();
            return phone != null ? "user-" + phone.substring(Math.max(0, phone.length() - 4)) : "user-" + userId;
        }
        if (request.getHeader("X-Client-Key") == null) return "api";
        return "client-" + scope().substring(0, 10);
    }

    private static String digest(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
