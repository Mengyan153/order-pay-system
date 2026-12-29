package com.privacy.orderpay.common;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/** 输出时按字段脱敏。旧数据不符合格式时隐藏整个字段，不回退到明文。 */
public final class PrivacyMask {
    private PrivacyMask() {}

    /** 手机号：138****5678 */
    public static String phone(String value) {
        if (value == null) return null;
        return value.matches("1[3-9][0-9]{9}") ? value.substring(0, 3) + "****" + value.substring(7) : "****";
    }

    /** 落库用紧凑脱敏：6222********1234 */
    public static String cardStore(String value) {
        if (value == null) return null;
        if (value.matches("[0-9]{4}\\*{8}[0-9]{4}")) return value;
        if (!value.matches("[0-9]{16,19}")) return null;
        return value.substring(0, 4) + "********" + value.substring(value.length() - 4);
    }

    /** 展示用分组脱敏：6222 **** **** 1234 */
    public static String card(String value) {
        if (value == null) return null;
        if (value.matches("[0-9]{4} \\*{4} \\*{4} [0-9]{4}")) return value;
        if (value.matches("[0-9]{4}\\*{8}[0-9]{4}")) {
            return value.substring(0, 4) + " **** **** " + value.substring(12);
        }
        if (!value.matches("[0-9]{16,19}")) return "****";
        return value.substring(0, 4) + " **** **** " + value.substring(value.length() - 4);
    }

    public static class PhoneSerializer extends JsonSerializer<String> {
        @Override
        public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeString(phone(value));
        }
    }

    public static class CardSerializer extends JsonSerializer<String> {
        @Override
        public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            gen.writeString(card(value));
        }
    }
}
