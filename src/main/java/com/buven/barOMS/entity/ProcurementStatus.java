package com.buven.barOMS.entity;

import java.util.Arrays;

public enum ProcurementStatus {
    PENDING_APPROVAL("Pending Approval"),
    APPROVED("Approved"),
    DECLINED("Declined"),
    PARTIALLY_RECEIVED("Partially Received"),
    RECEIVED("Received"),
    CANCELLED("Cancelled");

    private final String label;

    ProcurementStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ProcurementStatus fromValue(String value) {
        return Arrays.stream(values())
                .filter(status -> status.name().equalsIgnoreCase(value) || status.label.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported procurement status: " + value));
    }
}
