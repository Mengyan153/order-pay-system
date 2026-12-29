package com.privacy.orderpay.dto;

import java.math.BigDecimal;

public record OrderBreakdown(String status, long quantity, BigDecimal amount) {}
