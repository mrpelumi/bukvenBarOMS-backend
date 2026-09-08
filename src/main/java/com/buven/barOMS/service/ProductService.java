package com.buven.barOMS.service;

import com.buven.barOMS.dto.ProductRequest;
import com.buven.barOMS.dto.ProductResponse;
import com.buven.barOMS.dto.ProductStatusUpdateRequest;
import com.buven.barOMS.dto.ProductUpdateRequest;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.mapper.ProductMapper;
import com.buven.barOMS.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product SKU already exists.");
        }

        Product product = productMapper.toEntity(request);
        validateProductRules(product);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {
        return productRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(productMapper::toResponse)
                .toList();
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
