package com.buven.barOMS.mapper;

import com.buven.barOMS.dto.StockMovementResponse;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.entity.StockMovement;
import com.buven.barOMS.entity.StockMovementDirection;
import com.buven.barOMS.entity.StockMovementType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Mapper(componentModel = "spring", uses = OwnerNameMapper.class)
public interface StockMovementMapper {

    @Mapping(target = "date", source = "createdAt", qualifiedByName = "movementDate")
    @Mapping(target = "product", source = "product.name")
    @Mapping(target = "ownerId", source = "ownerId", qualifiedByName = "ownerName")
    @Mapping(target = "location", source = "location", qualifiedByName = "locationLabel")
    @Mapping(target = "type", source = "type", qualifiedByName = "typeLabel")
    @Mapping(target = "direction", source = "direction", qualifiedByName = "directionLabel")
    @Mapping(target = "quantity", source = ".", qualifiedByName = "signedQuantity")
    @Mapping(target = "user", source = "performedBy")
    StockMovementResponse toResponse(StockMovement movement);

    @Named("movementDate")
    default String movementDate(OffsetDateTime createdAt) {
        return createdAt.format(DateTimeFormatter.ofPattern("MMM d, yyyy '·' HH:mm", Locale.ENGLISH));
    }

    @Named("locationLabel")
    default String locationLabel(ReceivingLocation location) {
        return location.getLabel();
    }

    @Named("typeLabel")
    default String typeLabel(StockMovementType type) {
        return type.getLabel();
    }

    @Named("directionLabel")
    default String directionLabel(StockMovementDirection direction) {
        return direction.getLabel();
    }

    @Named("signedQuantity")
    default String signedQuantity(StockMovement movement) {
        return movement.getDirection().getSign() + movement.getQuantity();
    }
}
