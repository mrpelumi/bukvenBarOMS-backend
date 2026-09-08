package com.buven.barOMS.entity;

import java.util.Arrays;

public enum ReceivingLocation {
    COLD_STORAGE("Cold Storage"),
    MAIN_BAR("Main Bar");

    private final String label;

    ReceivingLocation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ReceivingLocation fromLabel(String label) {
        return Arrays.stream(values())
                .filter(location -> location.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported receiving location: " + label));
    }
}
