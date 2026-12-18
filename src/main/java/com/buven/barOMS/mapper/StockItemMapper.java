package com.buven.barOMS.mapper;

import com.buven.barOMS.dto.StockItemResponse;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.entity.StockItem;
import com.buven.barOMS.entity.StockStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = OwnerNameMapper.class)
public interface StockItemMapper {

    @Mapping(target = "name", source = "product.name")
    @Mapping(target = "sku", source = "product.sku")
    @Mapping(target = "ownerId", source = "ownerId", qualifiedByName = "ownerName")
    @Mapping(target = "category", source = "product.category.name")
    @Mapping(target = "location", source = "location", qualifiedByName = "locationLabel")
    @Mapping(target = "reorder", source = "reorderLevel")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusLabel")
    StockItemResponse toResponse(StockItem stockItem);

    @Named("locationLabel")
    default String locationLabel(ReceivingLocation location) {
        return location.getLabel();
    }

    @Named("statusLabel")
    default String statusLabel(StockStatus status) {
        return status.getLabel();
    }
}
