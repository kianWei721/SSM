package com.domain;

public enum ListingStatus {
    PENDING("委托审核"), AVAILABLE("未成交"), CLOSED("已成交"), WITHDRAWN("已下架");

    private final String value;
    ListingStatus(String value) { this.value = value; }
    public String value() { return value; }
    public boolean permits(ListingStatus next) {
        return switch (this) {
            case PENDING -> next == AVAILABLE || next == WITHDRAWN;
            case AVAILABLE -> next == CLOSED || next == WITHDRAWN;
            case CLOSED, WITHDRAWN -> false;
        };
    }
    public static ListingStatus from(String value) {
        for (ListingStatus state : values()) if (state.value.equals(value)) return state;
        throw new IllegalArgumentException("Unknown listing status");
    }
}
