package com.buven.barOMS.dto;

public record StockMovementResponse(
        String id,
        String ownerId,
        String date,
        String product,
        String location,
        String type,
        String direction,
        String quantity,
        String reference,
        String user,
        String reason
) {
}
