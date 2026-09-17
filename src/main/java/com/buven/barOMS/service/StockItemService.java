package com.buven.barOMS.service;

import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.StockItemResponse;
import com.buven.barOMS.dto.StockAdjustmentRequest;
import com.buven.barOMS.dto.StockMovementResponse;
import com.buven.barOMS.dto.StockTransferRequest;
import com.buven.barOMS.entity.ProcurementOrder;
import com.buven.barOMS.entity.ProcurementOrderItem;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.entity.StockAdjustmentReason;
import com.buven.barOMS.entity.StockItem;
import com.buven.barOMS.entity.StockMovement;
import com.buven.barOMS.entity.StockMovementDirection;
import com.buven.barOMS.entity.StockMovementType;
import com.buven.barOMS.mapper.StockItemMapper;
import com.buven.barOMS.mapper.StockMovementMapper;
import com.buven.barOMS.repository.ProductRepository;
import com.buven.barOMS.repository.StockMovementRepository;
import com.buven.barOMS.repository.StockItemRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

@Service
public class StockItemService {
    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockItemMapper stockItemMapper;
    private final StockMovementMapper stockMovementMapper;
    private final CurrentUserService currentUserService;

    public StockItemService(
            StockItemRepository stockItemRepository,
            StockMovementRepository stockMovementRepository,
            ProductRepository productRepository,
            StockItemMapper stockItemMapper,
            StockMovementMapper stockMovementMapper,
            CurrentUserService currentUserService
    ) {
        this.stockItemRepository = stockItemRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
        this.stockItemMapper = stockItemMapper;
        this.stockMovementMapper = stockMovementMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<StockItemResponse> getStockItems(int page) {
        return PaginatedResponse.from(stockItemRepository.findAllByOrderByUpdatedAtDesc(pageable(page))
                .map(stockItemMapper::toResponse));
    }

    @Transactional
    public StockMovementResponse adjustStock(StockAdjustmentRequest request, String authorizationHeader) {
        String ownerId = currentUserService.currentUser(authorizationHeader).ownerId();
        Product product = productRepository.findBySkuIgnoreCase(request.productSku())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        ReceivingLocation location = ReceivingLocation.fromLabel(request.location());
        StockAdjustmentReason adjustmentReason = StockAdjustmentReason.fromLabel(request.reason());
        StockItem stockItem = stockItemRepository.findByProductAndLocation(product, location)
                .orElseGet(() -> {
                    if (adjustmentReason == StockAdjustmentReason.COUNT_VARIANCE
                            && request.actualQuantity() != null
                            && request.actualQuantity() > 0) {
                        return findOrCreateStockItem(product, location, ownerId);
                    }

                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No stock exists at the selected location");
                });

        AdjustmentQuantity adjustmentQuantity = adjustmentQuantity(request, adjustmentReason, stockItem);

        if (adjustmentQuantity.direction() == StockMovementDirection.IN) {
            stockItem.receive(adjustmentQuantity.quantity(), adjustmentUnitCost(stockItem, product));
        } else {
            stockItem.issue(adjustmentQuantity.quantity());
        }

        StockItem savedStockItem = stockItemRepository.save(stockItem);
        StockMovement movement = stockMovementRepository.save(adjustmentMovement(
                savedStockItem,
                product,
                location,
                ownerId,
                adjustmentQuantity.direction(),
                adjustmentQuantity.quantity(),
                adjustmentReference(),
                adjustmentReason(adjustmentReason, request.notes())
        ));

        return stockMovementMapper.toResponse(movement);
    }

    @Transactional
    public List<StockMovementResponse> transferStock(StockTransferRequest request, String authorizationHeader) {
        String ownerId = currentUserService.currentUser(authorizationHeader).ownerId();
        Product product = productRepository.findBySkuIgnoreCase(request.productSku())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        ReceivingLocation sourceLocation = ReceivingLocation.fromLabel(request.fromLocation());
        ReceivingLocation destinationLocation = ReceivingLocation.fromLabel(request.toLocation());

        if (sourceLocation == destinationLocation) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source and destination must be different");
        }

        StockItem sourceStockItem = stockItemRepository.findByProductAndLocation(product, sourceLocation)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No stock exists at the source location"));

        if (sourceStockItem.getAvailable() < request.quantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transfer quantity is greater than available stock");
        }

        StockItem destinationStockItem = findOrCreateStockItem(product, destinationLocation, ownerId);
        BigDecimal transferUnitCost = transferUnitCost(sourceStockItem, product);
        String reference = transferReference();
        String reason = transferReason(sourceLocation, destinationLocation, request.notes());

        sourceStockItem.issue(request.quantity());
        destinationStockItem.receive(request.quantity(), transferUnitCost);

        StockItem savedSourceStockItem = stockItemRepository.save(sourceStockItem);
        StockItem savedDestinationStockItem = stockItemRepository.save(destinationStockItem);

        List<StockMovement> movements = stockMovementRepository.saveAll(List.of(
                transferMovement(
                        savedSourceStockItem,
                        product,
                        sourceLocation,
                        ownerId,
                        StockMovementType.TRANSFER_OUT,
                        StockMovementDirection.OUT,
                        request.quantity(),
                        reference,
                        reason
                ),
                transferMovement(
                        savedDestinationStockItem,
                        product,
                        destinationLocation,
                        ownerId,
                        StockMovementType.TRANSFER_IN,
                        StockMovementDirection.IN,
                        request.quantity(),
                        reference,
                        reason
                )
        ));

        return movements.stream()
                .map(stockMovementMapper::toResponse)
                .toList();
    }

    @Transactional
    public void receivePurchaseOrder(ProcurementOrder procurementOrder, String ownerId) {
        if (stockMovementRepository.existsByReferenceAndType(
                procurementOrder.getPurchaseOrderNumber(),
                StockMovementType.PURCHASE_RECEIPT
        )) {
            return;
        }

        ReceivingLocation receivingLocation = procurementOrder.getReceivingLocation();

        for (ProcurementOrderItem item : procurementOrder.getItems()) {
            StockItem stockItem = findOrCreateStockItem(item.getProduct(), receivingLocation, ownerId);
            stockItem.receive(item.getQuantity(), item.getUnitCost());
            StockItem savedStockItem = stockItemRepository.save(stockItem);
            stockMovementRepository.save(purchaseReceiptMovement(procurementOrder, item, savedStockItem, ownerId));
        }
    }

    private StockMovement purchaseReceiptMovement(
            ProcurementOrder procurementOrder,
            ProcurementOrderItem item,
            StockItem stockItem,
            String ownerId
    ) {
        StockMovement movement = new StockMovement();
        movement.setStockItem(stockItem);
        movement.setProduct(item.getProduct());
        movement.setOwnerId(ownerId);
        movement.setLocation(procurementOrder.getReceivingLocation());
        movement.setType(StockMovementType.PURCHASE_RECEIPT);
        movement.setDirection(StockMovementDirection.IN);
        movement.setQuantity(item.getQuantity());
        movement.setReference(procurementOrder.getPurchaseOrderNumber());
        movement.setPerformedBy("Inventory Officer");
        movement.setReason("Procurement received");

        return movement;
    }

    private StockMovement adjustmentMovement(
            StockItem stockItem,
            Product product,
            ReceivingLocation location,
            String ownerId,
            StockMovementDirection direction,
            Integer quantity,
            String reference,
            String reason
    ) {
        StockMovement movement = new StockMovement();
        movement.setStockItem(stockItem);
        movement.setProduct(product);
        movement.setOwnerId(ownerId);
        movement.setLocation(location);
        movement.setType(StockMovementType.ADJUSTMENT);
        movement.setDirection(direction);
        movement.setQuantity(quantity);
        movement.setReference(reference);
        movement.setPerformedBy("Inventory Officer");
        movement.setReason(reason);

        return movement;
    }

    private AdjustmentQuantity adjustmentQuantity(
            StockAdjustmentRequest request,
            StockAdjustmentReason reason,
            StockItem stockItem
    ) {
        if (reason == StockAdjustmentReason.COUNT_VARIANCE) {
            if (request.systemQuantity() == null || request.actualQuantity() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "System and actual quantities are required for count variance");
            }

            if (!request.systemQuantity().equals(stockItem.getAvailable())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock quantity has changed. Refresh the page and try again");
            }

            int variance = request.actualQuantity() - request.systemQuantity();

            if (variance == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Actual quantity must be different from system quantity");
            }

            return new AdjustmentQuantity(
                    Math.abs(variance),
                    variance > 0 ? StockMovementDirection.IN : StockMovementDirection.OUT
            );
        }

        if (request.quantity() == null || request.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adjustment quantity must be greater than zero");
        }

        if (stockItem.getAvailable() < request.quantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adjustment quantity is greater than available stock");
        }

        return new AdjustmentQuantity(request.quantity(), StockMovementDirection.OUT);
    }

    private StockMovement transferMovement(
            StockItem stockItem,
            Product product,
            ReceivingLocation location,
            String ownerId,
            StockMovementType type,
            StockMovementDirection direction,
            Integer quantity,
            String reference,
            String reason
    ) {
        StockMovement movement = new StockMovement();
        movement.setStockItem(stockItem);
        movement.setProduct(product);
        movement.setOwnerId(ownerId);
        movement.setLocation(location);
        movement.setType(type);
        movement.setDirection(direction);
        movement.setQuantity(quantity);
        movement.setReference(reference);
        movement.setPerformedBy("Inventory Officer");
        movement.setReason(reason);

        return movement;
    }

    private BigDecimal transferUnitCost(StockItem sourceStockItem, Product product) {
        if (sourceStockItem.getAverageUnitCost().compareTo(BigDecimal.ZERO) > 0) {
            return sourceStockItem.getAverageUnitCost();
        }

        if (sourceStockItem.getLastUnitCost().compareTo(BigDecimal.ZERO) > 0) {
            return sourceStockItem.getLastUnitCost();
        }

        return product.getCostPrice() == null ? BigDecimal.ZERO : product.getCostPrice();
    }

    private BigDecimal adjustmentUnitCost(StockItem stockItem, Product product) {
        if (stockItem.getAverageUnitCost().compareTo(BigDecimal.ZERO) > 0) {
            return stockItem.getAverageUnitCost();
        }

        return product.getCostPrice() == null ? BigDecimal.ZERO : product.getCostPrice();
    }

    private String transferReference() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));

        return "TR-" + now.getYear() + "-" + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT);
    }

    private String adjustmentReference() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));

        return "ADJ-" + now.getYear() + "-" + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT);
    }

    private String transferReason(ReceivingLocation sourceLocation, ReceivingLocation destinationLocation, String notes) {
        String transferPath = sourceLocation.getLabel() + " to " + destinationLocation.getLabel();

        if (notes == null || notes.isBlank()) {
            return "Stock transfer: " + transferPath;
        }

        return notes.trim();
    }

    private String adjustmentReason(StockAdjustmentReason reason, String notes) {
        if (notes == null || notes.isBlank()) {
            return "Stock adjustment: " + reason.getLabel();
        }

        return reason.getLabel() + ": " + notes.trim();
    }

    private StockItem findOrCreateStockItem(Product product, ReceivingLocation location, String ownerId) {
        StockItem stockItem = stockItemRepository.findByProductAndLocation(product, location)
                .orElseGet(StockItem::new);

        stockItem.setProduct(product);
        if (stockItem.getOwnerId() == null || stockItem.getOwnerId().isBlank()) {
            stockItem.setOwnerId(ownerId);
        }
        stockItem.setLocation(location);
        stockItem.setMinStockLevel(product.getMinStockLevel());
        stockItem.setReorderLevel(product.getReorderLevel());
        stockItem.setMaxStockLevel(product.getMaxStockLevel());

        return stockItem;
    }

    private PageRequest pageable(int page) {
        return PageRequest.of(Math.max(page, 0), 10);
    }

    private record AdjustmentQuantity(Integer quantity, StockMovementDirection direction) {
    }
}
