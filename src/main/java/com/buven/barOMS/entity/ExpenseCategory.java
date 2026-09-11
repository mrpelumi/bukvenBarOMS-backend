package com.buven.barOMS.entity;

import java.util.Arrays;

public enum ExpenseCategory {
    OPERATIONS("Operations"),
    UTILITIES("Utilities"),
    REPAIRS("Repairs"),
    MARKETING("Marketing"),
    STAFF_WELFARE("Staff Welfare"),
    LOGISTICS("Logistics"),
    OTHERS("Others");

    private final String label;

    ExpenseCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ExpenseCategory fromLabel(String label) {
        return Arrays.stream(values())
                .filter(category -> category.name().equalsIgnoreCase(label)
                        || category.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported expense category: " + label));
    }
}
