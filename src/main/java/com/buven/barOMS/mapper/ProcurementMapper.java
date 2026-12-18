package com.buven.barOMS.mapper;

import com.buven.barOMS.dto.ProcurementOrderItemResponse;
import com.buven.barOMS.dto.ProcurementResponse;
import com.buven.barOMS.entity.ProcurementOrder;
import com.buven.barOMS.entity.ProcurementOrderItem;
import com.buven.barOMS.entity.ProcurementStatus;
import com.buven.barOMS.entity.ReceivingLocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = OwnerNameMapper.class)
public interface ProcurementMapper {

    @Mapping(target = "id", source = "purchaseOrderNumber")
    @Mapping(target = "ownerId", source = "ownerId", qualifiedByName = "ownerName")
    @Mapping(target = "receivingLocation", source = "receivingLocation", qualifiedByName = "receivingLocationLabel")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusLabel")
    ProcurementResponse toResponse(ProcurementOrder procurementOrder);

    @Mapping(target = "productSku", source = "product.sku")
    ProcurementOrderItemResponse toResponse(ProcurementOrderItem item);

    @Named("receivingLocationLabel")
    default String receivingLocationLabel(ReceivingLocation receivingLocation) {
        return receivingLocation.getLabel();
    }

    @Named("statusLabel")
    default String statusLabel(ProcurementStatus status) {
        return status.getLabel();
    }
}
