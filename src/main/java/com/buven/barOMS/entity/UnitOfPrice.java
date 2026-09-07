package com.buven.barOMS.entity;

import java.util.Arrays;

public enum UnitOfPrice {
    BOTTLE_330_ML("Bottle (330ml)"),
    BOTTLE_500_ML("Bottle (500ml)"),
    BOTTLE_750_ML("Bottle (750ml)"),
    BOTTLE_1L("Bottle (1L)"),
    CAN_330_ML("Can (330ml)"),
    CRATE("Crate");

    private final String unitLabel;

    UnitOfPrice(String unitLabel){
        this.unitLabel = unitLabel;
    }

    public String getUnitLabel(){
        return unitLabel;
    }

    public static UnitOfPrice fromLabel(String label) {
        return Arrays.stream(values())
                .filter(unit -> unit.unitLabel.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported product unit of price: " + label));
    }
}
