package com.domain;

public enum AppointmentStatus {
    PENDING("申请"), ACCEPTED("同意"), REJECTED("不同意"), CANCELLED("已取消");

    private final String value;
    AppointmentStatus(String value) { this.value = value; }
    public String value() { return value; }
    public boolean permits(AppointmentStatus next) { return this == PENDING && next != PENDING && next != null; }
    public static AppointmentStatus from(String value) {
        if (value == null) return PENDING; // historical rows without explicit status
        for (AppointmentStatus state : values()) if (state.value.equals(value)) return state;
        throw new IllegalArgumentException("Unknown appointment status");
    }
}
