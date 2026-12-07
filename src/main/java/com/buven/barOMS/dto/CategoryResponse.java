package com.buven.barOMS.dto;

public record CategoryResponse(
        String id,
        String name,
        String color,
        Boolean active,
        long productCount
) {
}
