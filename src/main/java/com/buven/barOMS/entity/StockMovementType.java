package com.buven.barOMS.entity;

public enum StockMovementType {
    SALE("Sale"),
    PURCHASE_RECEIPT("Purchase Receipt"),
    TRANSFER_IN("Transfer In"),
    TRANSFER_OUT("Transfer Out"),
    ADJUSTMENT("Adjustment");

    private final String label;

    StockMovementType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
