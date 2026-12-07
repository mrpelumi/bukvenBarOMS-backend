package com.buven.barOMS.entity;

import java.util.Arrays;

public enum UnitOfPrice {
    ML_100("100 mL", 100),
    ML_200("200 mL", 200),
    ML_250("250 mL", 250),
    ML_330("330 mL", 330),
    ML_500("500 mL", 500),
    ML_750("750 mL", 750),
    ML_1000("1,000 mL", 1_000),
    ML_1500("1,500 mL", 1_500),
    ML_2000("2,000 mL", 2_000),
    ML_3000("3,000 mL", 3_000),
    ML_5000("5,000 mL", 5_000);

    private final String unitLabel;
    private final int volumeMilliliters;

    UnitOfPrice(String unitLabel, int volumeMilliliters) {
        this.unitLabel = unitLabel;
        this.volumeMilliliters = volumeMilliliters;
    }

    public String getUnitLabel(){
        return unitLabel;
    }

    public int getVolumeMilliliters() {
        return volumeMilliliters;
    }

    public static UnitOfPrice fromLabel(String label) {
        return Arrays.stream(values())
                .filter(unit -> unit.unitLabel.equalsIgnoreCase(label)
                        || unit.name().equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported product unit of price: " + label));
    }
}
