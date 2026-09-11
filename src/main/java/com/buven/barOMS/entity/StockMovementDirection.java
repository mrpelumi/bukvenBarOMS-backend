package com.buven.barOMS.entity;

public enum StockMovementDirection {
    IN("In", "+"),
    OUT("Out", "-");

    private final String label;
    private final String sign;

    StockMovementDirection(String label, String sign) {
        this.label = label;
        this.sign = sign;
    }

    public String getLabel() {
        return label;
    }

    public String getSign() {
        return sign;
    }
}
