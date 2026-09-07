package com.buven.barOMS.entity;

import java.util.Arrays;

public enum Category {
    BEER("Beer"),
    WINE("Wine"),
    CHAMPAGNE("Champagne"),
    COCKTAILS("Cocktails"),
    MIXERS("Mixers"),
    SPIRITS("Spirits");

    private final String categoryLabel;

    Category(String categoryLabel){
        this.categoryLabel = categoryLabel;
    }

    public String getCategoryLabel(){
        return categoryLabel;
    }

    public static Category fromLabel(String label) {
        return Arrays.stream(values())
                .filter(category -> category.categoryLabel.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported product category: " + label));
    }
}
