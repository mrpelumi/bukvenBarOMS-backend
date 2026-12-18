package com.buven.barOMS.entity;

import java.util.Arrays;

public enum ReceivingLocation {
    COLD_STORAGE("Cold Storage"),
    MAIN_BAR("Main Bar"),
    STORE("Store"),
    OUTDOOR_BAR("Outdoor Bar"),
    KITCHEN("Kitchen"),
    OFF_SITE_WAREHOUSE("Off-site Warehouse");

    private final String label;

    ReceivingLocation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ReceivingLocation fromLabel(String label) {
        String normalizedInput = normalize(label);
        return Arrays.stream(values())
                .filter(location -> normalize(location.label).equals(normalizedInput)
                        || normalize(location.name()).equals(normalizedInput))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported receiving location: " + label));
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("[^A-Za-z0-9]", "").toLowerCase(java.util.Locale.ROOT);
    }
}
