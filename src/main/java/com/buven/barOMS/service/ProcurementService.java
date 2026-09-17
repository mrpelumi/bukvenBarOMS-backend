package com.buven.barOMS.service;

import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.ProcurementOrderItemRequest;
import com.buven.barOMS.dto.ProcurementRequest;
import com.buven.barOMS.dto.ProcurementResponse;
import com.buven.barOMS.dto.ProcurementStatusUpdateRequest;
import com.buven.barOMS.dto.ProcurementUpdateRequest;
import com.buven.barOMS.entity.ProcurementOrder;
import com.buven.barOMS.entity.ProcurementOrderItem;
import com.buven.barOMS.entity.ProcurementStatus;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.mapper.ProcurementMapper;
import com.buven.barOMS.repository.ProcurementRepository;
import com.buven.barOMS.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProcurementService {
    private final ProcurementRepository procurementRepository;
    private final ProductRepository productRepository;
    private final ProcurementMapper procurementMapper;
    private final StockItemService stockItemService;
    private final CurrentUserService currentUserService;

    public ProcurementService(
            ProcurementRepository procurementRepository,
            ProductRepository productRepository,
            ProcurementMapper procurementMapper,
            StockItemService stockItemService,
            CurrentUserService currentUserService
    ) {
        this.procurementRepository = procurementRepository;
        this.productRepository = productRepository;
        this.procurementMapper = procurementMapper;
        this.stockItemService = stockItemService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ProcurementResponse createPurchaseOrder(ProcurementRequest request, String authorizationHeader) {
        validateUniqueProducts(request.items());
        String ownerId = currentUserService.currentUser(authorizationHeader).ownerId();

        ProcurementOrder procurementOrder = new ProcurementOrder();
        procurementOrder.setOwnerId(ownerId);
        procurementOrder.setPurchaseNeed(request.purchaseNeed());
        procurementOrder.setSupplier(request.supplier());
        procurementOrder.setExpectedDelivery(request.expectedDelivery());
        procurementOrder.setReceivingLocation(ReceivingLocation.fromLabel(request.receivingLocation()));
        procurementOrder.setStatus(ProcurementStatus.PENDING_APPROVAL);

        request.items().forEach(itemRequest -> procurementOrder.addItem(toEntity(itemRequest)));

        return procurementMapper.toResponse(procurementRepository.save(procurementOrder));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ProcurementResponse> getPurchaseOrders(String status, int page) {
        Page<ProcurementOrder> procurementOrders = status == null || status.isBlank()
                ? procurementRepository.findAllByOrderByUpdatedAtDesc(pageable(page))
                : findPurchaseOrdersByStatus(status, page);

        return PaginatedResponse.from(procurementOrders.map(procurementMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProcurementResponse getPurchaseOrderByNumber(String purchaseOrderNumber) {
        return procurementMapper.toResponse(findPurchaseOrderByNumber(purchaseOrderNumber));
    }

    @Transactional
    public ProcurementResponse updatePurchaseOrderByNumber(
            String purchaseOrderNumber,
            ProcurementUpdateRequest request,
            String authorizationHeader
    ) {
        String ownerId = currentUserService.currentUser(authorizationHeader).ownerId();
        validateUniqueProducts(request.items());

        ProcurementOrder procurementOrder = findPurchaseOrderByNumber(purchaseOrderNumber);
        if (Boolean.TRUE.equals(procurementOrder.getStockPosted())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Received purchase orders cannot be edited after stock has been posted."
            );
        }

        procurementOrder.setPurchaseNeed(request.purchaseNeed());
        procurementOrder.setSupplier(request.supplier());
        procurementOrder.setExpectedDelivery(request.expectedDelivery());
        procurementOrder.setReceivingLocation(ReceivingLocation.fromLabel(request.receivingLocation()));
        procurementOrder.setStatus(ProcurementStatus.fromValue(request.status()));
        procurementOrder.replaceItems(request.items()
                .stream()
                .map(this::toEntity)
                .toList());
        postStockIfReceived(procurementOrder, ownerId);

        return procurementMapper.toResponse(procurementRepository.save(procurementOrder));
    }

    @Transactional
    public ProcurementResponse updatePurchaseOrderStatusByNumber(
            String purchaseOrderNumber,
            ProcurementStatusUpdateRequest request,
            String authorizationHeader
    ) {
        String ownerId = currentUserService.currentUser(authorizationHeader).ownerId();
        ProcurementOrder procurementOrder = findPurchaseOrderByNumber(purchaseOrderNumber);
        procurementOrder.setStatus(ProcurementStatus.fromValue(request.status()));
        postStockIfReceived(procurementOrder, ownerId);

        return procurementMapper.toResponse(procurementRepository.save(procurementOrder));
    }

    private void postStockIfReceived(ProcurementOrder procurementOrder, String ownerId) {
        if (procurementOrder.getStatus() != ProcurementStatus.RECEIVED
                || Boolean.TRUE.equals(procurementOrder.getStockPosted())) {
            return;
        }

        stockItemService.receivePurchaseOrder(procurementOrder, ownerId);
        procurementOrder.setStockPosted(true);
    }

    private Page<ProcurementOrder> findPurchaseOrdersByStatus(String status, int page) {
        ProcurementStatus procurementStatus = ProcurementStatus.fromValue(status);

        return procurementRepository.findAllByStatusOrderByUpdatedAtDesc(procurementStatus, pageable(page));
    }

    private PageRequest pageable(int page) {
        return PageRequest.of(Math.max(page, 0), 10);
    }

    private ProcurementOrder findPurchaseOrderByNumber(String purchaseOrderNumber) {
        return procurementRepository.findByPurchaseOrderNumberIgnoreCase(purchaseOrderNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Purchase order not found: " + purchaseOrderNumber
                ));
    }

    private ProcurementOrderItem toEntity(ProcurementOrderItemRequest request) {
        Product product = productRepository.findBySkuIgnoreCase(request.productSku())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Product not found for SKU: " + request.productSku()
                ));

        ProcurementOrderItem item = new ProcurementOrderItem();
        item.setProduct(product);
        item.setQuantity(request.quantity());
        item.setUnitCost(request.unitCost());

        return item;
    }

    private void validateUniqueProducts(List<ProcurementOrderItemRequest> items) {
        Set<String> productSkus = new HashSet<>();

        for (ProcurementOrderItemRequest item : items) {
            if (!productSkus.add(item.productSku().toUpperCase())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Each product can only be selected once."
                );
            }
        }
    }
}
