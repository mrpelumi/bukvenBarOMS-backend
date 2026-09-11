package com.buven.barOMS.entity;

public enum SalesBatchStatus {
    COMPLETED("Completed");

    private final String label;

    SalesBatchStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
