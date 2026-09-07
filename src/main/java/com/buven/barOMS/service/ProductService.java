package com.buven.barOMS.service;

import com.buven.barOMS.dto.ProductRequest;
import com.buven.barOMS.dto.ProductResponse;
import com.buven.barOMS.entity.Category;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.UnitOfPrice;
import com.buven.barOMS.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySkuIgnoreCase(request.sku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product SKU already exists.");
        }

        Product product = new Product();
        product.setActive(request.active());
        product.setProductImageUrl(request.productImageUrl());
        product.setName(request.name());
        product.setSku(request.sku());
        product.setDescription(request.description());
        product.setCategory(Category.fromLabel(request.category()));
        product.setBrand(request.brand());
        product.setUnitOfPrice(UnitOfPrice.fromLabel(request.unitOfPrice()));
        product.setCostPrice(request.costPrice());
        product.setSellingPrice(request.sellingPrice());
        product.setMinStockLevel(request.minStockLevel());
        product.setReorderLevel(request.reorderLevel());
        product.setMaxStockLevel(request.maxStockLevel());

        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId().toString(),
                product.getActive(),
                product.getProductImageUrl(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getCategory().getCategoryLabel(),
                product.getBrand(),
                product.getUnitOfPrice().getUnitLabel(),
                product.getCostPrice(),
                product.getSellingPrice(),
                product.getMinStockLevel(),
                product.getReorderLevel(),
                product.getMaxStockLevel(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
