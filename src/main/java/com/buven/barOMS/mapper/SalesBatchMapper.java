package com.buven.barOMS.mapper;

import com.buven.barOMS.dto.SalesBatchItemResponse;
import com.buven.barOMS.dto.SalesBatchPaymentResponse;
import com.buven.barOMS.dto.SalesBatchResponse;
import com.buven.barOMS.entity.SalesBatch;
import com.buven.barOMS.entity.SalesBatchItem;
import com.buven.barOMS.entity.SalesBatchPayment;
import org.springframework.stereotype.Component;

@Component
public class SalesBatchMapper {
    private final OwnerNameMapper ownerNameMapper;

    public SalesBatchMapper(OwnerNameMapper ownerNameMapper) {
        this.ownerNameMapper = ownerNameMapper;
    }

    public SalesBatchResponse toResponse(SalesBatch salesBatch) {
        return new SalesBatchResponse(
                salesBatch.getId().toString(),
                salesBatch.getBatchNumber(),
                ownerNameMapper.ownerName(salesBatch.getOwnerId()),
                salesBatch.getStatus().getLabel(),
                salesBatch.getLocation() == null ? null : salesBatch.getLocation().getLabel(),
                salesBatch.getItems().stream().map(this::toItemResponse).toList(),
                salesBatch.getPayments().stream().map(this::toPaymentResponse).toList(),
                salesBatch.getTotalAmount(),
                salesBatch.getCreatedAt(),
                salesBatch.getUpdatedAt()
        );
    }

    private SalesBatchItemResponse toItemResponse(SalesBatchItem item) {
        return new SalesBatchItemResponse(
                item.getId().toString(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }

    private SalesBatchPaymentResponse toPaymentResponse(SalesBatchPayment payment) {
        return new SalesBatchPaymentResponse(
                payment.getId().toString(),
                payment.getMethod(),
                payment.getAmount()
        );
    }
}
