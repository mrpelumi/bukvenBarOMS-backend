package com.buven.barOMS.service;

import com.buven.barOMS.dto.CreateSalesBatchItemRequest;
import com.buven.barOMS.dto.CreateSalesBatchRequest;
import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.SalesBatchResponse;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.entity.SalesBatch;
import com.buven.barOMS.entity.SalesBatchItem;
import com.buven.barOMS.entity.SalesBatchPayment;
import com.buven.barOMS.entity.StockItem;
import com.buven.barOMS.entity.StockMovement;
import com.buven.barOMS.entity.StockMovementDirection;
import com.buven.barOMS.entity.StockMovementType;
import com.buven.barOMS.mapper.SalesBatchMapper;
import com.buven.barOMS.repository.ProductRepository;
import com.buven.barOMS.repository.SalesBatchRepository;
import com.buven.barOMS.repository.StockItemRepository;
import com.buven.barOMS.repository.StockMovementRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class SalesBatchService {
    private final SalesBatchRepository salesBatchRepository;
    private final ProductRepository productRepository;
    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final SalesBatchMapper salesBatchMapper;
    private final CurrentUserService currentUserService;

    public SalesBatchService(
            SalesBatchRepository salesBatchRepository,
            ProductRepository productRepository,
            StockItemRepository stockItemRepository,
            StockMovementRepository stockMovementRepository,
            SalesBatchMapper salesBatchMapper,
            CurrentUserService currentUserService
    ) {
        this.salesBatchRepository = salesBatchRepository;
        this.productRepository = productRepository;
        this.stockItemRepository = stockItemRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.salesBatchMapper = salesBatchMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SalesBatchResponse> getSalesBatches(int page) {
        return PaginatedResponse.from(salesBatchRepository.findAllByOrderByCreatedAtDesc(pageable(page))
                .map(salesBatchMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SalesBatchResponse> getSalesBatchesForUser(int page, String userId, boolean admin) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user identity is required.");
        }
        var salesBatches = admin
                ? salesBatchRepository.findAllByOrderByCreatedAtDesc(pageable(page))
                : salesBatchRepository.findAllByOwnerIdOrderByCreatedAtDesc(userId, pageable(page));
        return PaginatedResponse.from(salesBatches.map(salesBatchMapper::toResponse));
    }

    @Transactional
    public SalesBatchResponse createSalesBatch(CreateSalesBatchRequest request, String authorizationHeader) {
        validateTotals(request);
        ReceivingLocation salesLocation = parseLocation(request.location());
        String ownerId = currentUserService.currentUser(authorizationHeader).ownerId();

        SalesBatch salesBatch = new SalesBatch();
        salesBatch.setBatchNumber(batchNumber());
        salesBatch.setOwnerId(ownerId);
        salesBatch.setLocation(salesLocation);
        salesBatch.setTotalAmount(request.totalAmount());

        Map<String, Product> productsBySku = new HashMap<>();
        Set<String> seenSkus = new HashSet<>();

        for (CreateSalesBatchItemRequest itemRequest : request.items()) {
            String skuKey = itemRequest.productSku().trim().toLowerCase(Locale.ROOT);

            if (!seenSkus.add(skuKey)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each product can only appear once in a sales batch");
            }

            Product product = productRepository.findBySkuIgnoreCase(itemRequest.productSku())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + itemRequest.productSku()));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product is inactive: " + product.getSku());
            }

            productsBySku.put(skuKey, product);
            salesBatch.addItem(salesBatchItem(itemRequest, product));
        }

        request.payments().forEach(paymentRequest -> {
            SalesBatchPayment payment = new SalesBatchPayment();
            payment.setMethod(paymentRequest.method().trim());
            payment.setAmount(paymentRequest.amount());
            salesBatch.addPayment(payment);
        });

        SalesBatch savedSalesBatch = salesBatchRepository.save(salesBatch);

        for (CreateSalesBatchItemRequest itemRequest : request.items()) {
            String skuKey = itemRequest.productSku().trim().toLowerCase(Locale.ROOT);
            issueStockFromLocation(
                    productsBySku.get(skuKey),
                    salesLocation,
                    itemRequest.quantity(),
                    savedSalesBatch.getBatchNumber(),
                    ownerId
            );
        }

        return salesBatchMapper.toResponse(savedSalesBatch);
    }

    private void validateTotals(CreateSalesBatchRequest request) {
        BigDecimal itemTotal = request.items()
                .stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paymentTotal = request.payments()
                .stream()
                .map(payment -> payment.amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (itemTotal.compareTo(request.totalAmount()) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sales total does not match the batch items");
        }

        if (paymentTotal.compareTo(request.totalAmount()) != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment total must match the sales total");
        }
    }

    private SalesBatchItem salesBatchItem(CreateSalesBatchItemRequest itemRequest, Product product) {
        SalesBatchItem item = new SalesBatchItem();
        item.setProduct(product);
        item.setQuantity(itemRequest.quantity());
        item.setUnitPrice(itemRequest.unitPrice());
        item.setLineTotal(itemRequest.unitPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));

        return item;
    }

    private void issueStockFromLocation(
            Product product,
            ReceivingLocation location,
            Integer quantity,
            String reference,
            String ownerId
    ) {
        StockItem stockItem = stockItemRepository.findByProductAndLocation(product, location)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No " + location.getLabel() + " stock exists for product: " + product.getSku()
                ));

        if (stockItem.getAvailable() < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient " + location.getLabel() + " stock for product: " + product.getSku()
            );
        }

        stockItem.issue(quantity);
        StockItem savedStockItem = stockItemRepository.save(stockItem);
        stockMovementRepository.save(saleMovement(savedStockItem, location, quantity, reference, ownerId));
    }

    private StockMovement saleMovement(
            StockItem stockItem,
            ReceivingLocation location,
            Integer quantity,
            String reference,
            String ownerId
    ) {
        StockMovement movement = new StockMovement();
        movement.setStockItem(stockItem);
        movement.setProduct(stockItem.getProduct());
        movement.setOwnerId(ownerId);
        movement.setLocation(location);
        movement.setType(StockMovementType.SALE);
        movement.setDirection(StockMovementDirection.OUT);
        movement.setQuantity(quantity);
        movement.setReference(reference);
        movement.setPerformedBy("Sales Terminal");
        movement.setReason("Sales batch finalized");

        return movement;
    }

    private ReceivingLocation parseLocation(String value) {
        if (value == null || value.isBlank()) {
            return ReceivingLocation.MAIN_BAR;
        }

        try {
            return ReceivingLocation.fromLabel(value);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    private String batchNumber() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));

        return "SAL-BAT-" + now.getYear() + "-"
                + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT);
    }

    private PageRequest pageable(int page) {
        return PageRequest.of(Math.max(page, 0), 10);
    }
}
