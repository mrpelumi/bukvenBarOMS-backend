package com.buven.barOMS.entity;

import java.util.Arrays;

public enum Category {
    BEER("Beer", "#B7791F"),
    WINE("Wine", "#7C3AED"),
    CHAMPAGNE("Champagne", "#A53036"),
    COCKTAILS("Cocktails", "#DB2777"),
    MIXERS("Mixers", "#036985"),
    SPIRITS("Spirits", "#2563EB");

    private final String categoryLabel;
    private final String categoryColor;

    Category(String categoryLabel, String categoryColor){
        this.categoryLabel = categoryLabel;
        this.categoryColor = categoryColor;
    }

    public String getCategoryLabel(){
        return categoryLabel;
    }

    public String getCategoryColor(){
        return categoryColor;
    }

    public static Category fromLabel(String label) {
        return Arrays.stream(values())
                .filter(category -> category.categoryLabel.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported product category: " + label));
    }
}
