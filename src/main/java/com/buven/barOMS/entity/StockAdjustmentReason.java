package com.buven.barOMS.entity;

import java.util.Arrays;

public enum StockAdjustmentReason {
    DAMAGE("Damage"),
    LOSS("Loss"),
    EXPIRY("Expiry"),
    COUNT_VARIANCE("Count Variance");

    private final String label;

    StockAdjustmentReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StockAdjustmentReason fromLabel(String label) {
        return Arrays.stream(values())
                .filter(reason -> reason.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported adjustment reason: " + label));
    }
}
