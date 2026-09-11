package com.buven.barOMS.entity;

public enum StockStatus {
    OUT_OF_STOCK("Out of Stock"),
    CRITICAL("Critical"),
    LOW("Low"),
    IN_STOCK("In Stock");

    private final String label;

    StockStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
