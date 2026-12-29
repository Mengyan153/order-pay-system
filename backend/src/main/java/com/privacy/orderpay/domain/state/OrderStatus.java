package com.privacy.orderpay.domain.state;

public final class OrderStatus {
    public static final String PENDING = "PENDING";
    public static final String PAYING = "PAYING";
    public static final String PAID = "PAID";
    public static final String REFUNDING = "REFUNDING";
    public static final String REFUNDED = "REFUNDED";
    public static final String CLOSED = "CLOSED";

    private OrderStatus() {
    }
}
