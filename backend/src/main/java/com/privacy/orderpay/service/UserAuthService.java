package com.privacy.orderpay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.common.PasswordHashes;
import com.privacy.orderpay.common.PrivacyMask;
import com.privacy.orderpay.dto.AuthRequest;
import com.privacy.orderpay.entity.UserAccount;
import com.privacy.orderpay.mapper.UserAccountMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserAuthService {
    private final UserAccountMapper users;

    /** phone 不回传明文，仅 maskedPhone 给前端展示。 */
    public record Profile(boolean authenticated, Long id, String phone, String maskedPhone, String nickname) {}

    @Transactional
    public UserAccount register(AuthRequest request) {
        String phone = normalizePhone(request.getPhone());
        String password = normalizePassword(request.getPassword());
        if (users.selectCount(new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getPhone, phone)) > 0) {
            throw new BusinessException("该手机号已注册，请直接登录");
        }
        UserAccount user = new UserAccount();
        user.setPhone(phone);
        user.setPasswordHash(PasswordHashes.create(password));
        user.setNickname(normalizeNickname(request.getNickname(), phone));
        user.setCreatedAt(LocalDateTime.now());
        users.insert(user);
        return user;
    }

    public UserAccount login(AuthRequest request) {
        String phone = normalizePhone(request.getPhone());
        String password = normalizePassword(request.getPassword());
        UserAccount user = users.selectOne(new LambdaQueryWrapper<UserAccount>().eq(UserAccount::getPhone, phone));
        if (user == null || !PasswordHashes.matches(password, user.getPasswordHash())) {
            throw new BusinessException("手机号或密码错误");
        }
        return user;
    }

    public UserAccount require(Long id) {
        UserAccount user = users.selectById(id);
        if (user == null) throw new BusinessException("用户不存在或已失效，请重新登录");
        return user;
    }

    public Profile profile(UserAccount user) {
        if (user == null) return new Profile(false, null, null, null, null);
        return new Profile(true, user.getId(), null, PrivacyMask.phone(user.getPhone()), user.getNickname());
    }

    private static String normalizePhone(String phone) {
        if (phone == null || !phone.matches("1[3-9][0-9]{9}")) {
            throw new BusinessException("请输入正确的 11 位手机号");
        }
        return phone;
    }

    private static String normalizePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 32) {
            throw new BusinessException("密码长度应为 8 至 32 位");
        }
        if (!password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            throw new BusinessException("密码需同时包含字母和数字");
        }
        return password;
    }

    private static String normalizeNickname(String nickname, String phone) {
        if (nickname == null || nickname.isBlank()) return "用户" + phone.substring(7);
        String value = nickname.strip();
        if (value.length() > 32) throw new BusinessException("昵称最多 32 个字符");
        return value;
    }
}
