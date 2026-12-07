package com.buven.barOMS.service;

import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.ProductRequest;
import com.buven.barOMS.dto.ProductResponse;
import com.buven.barOMS.dto.ProductStatusUpdateRequest;
import com.buven.barOMS.dto.ProductUpdateRequest;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.Category;
import com.buven.barOMS.mapper.ProductMapper;
import com.buven.barOMS.repository.ProductRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CurrentUserService currentUserService;
    private final CategoryService categoryService;

    public ProductService(
            ProductRepository productRepository,
            ProductMapper productMapper,
            CurrentUserService currentUserService,
            CategoryService categoryService
    ) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.currentUserService = currentUserService;
        this.categoryService = categoryService;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request, String authorizationHeader) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product SKU already exists.");
        }

        Product product = productMapper.toEntity(request);
        Category category = categoryService.requireActiveCategory(request.category());
        product.setCategory(category);
        product.setOwnerId(currentUserService.currentUser(authorizationHeader).ownerId());
        validateProductRules(product);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ProductResponse> getProducts(int page) {
        return PaginatedResponse.from(productRepository.findAllByOrderByUpdatedAtDesc(pageable(page))
                .map(productMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        return productMapper.toResponse(findProductBySku(sku));
    }

    @Transactional
    public ProductResponse updateProductBySku(String sku, ProductUpdateRequest request) {
        Product product = findProductBySku(sku);

        productMapper.updateProductFromRequest(request, product);
        validateProductRules(product);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProductStatusBySku(String sku, ProductStatusUpdateRequest request) {
        Product product = findProductBySku(sku);

        product.setActive(request.active());

        return productMapper.toResponse(productRepository.save(product));
    }

    private Product findProductBySku(String sku) {
        return productRepository.findBySkuIgnoreCase(sku)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found for SKU: " + sku
                ));
    }

    private PageRequest pageable(int page) {
        return PageRequest.of(Math.max(page, 0), 10);
    }

    private void validateProductRules(Product product) {
        if (product.getSellingPrice().compareTo(product.getCostPrice()) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selling price should be higher than cost price."
            );
        }

        if (product.getReorderLevel() < product.getMinStockLevel()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reorder level should be at least the minimum stock level."
            );
        }

        if (product.getMaxStockLevel() < product.getReorderLevel()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum stock should be at least the reorder level."
            );
        }
    }

}
