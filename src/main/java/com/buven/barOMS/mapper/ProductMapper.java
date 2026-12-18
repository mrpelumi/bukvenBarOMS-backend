package com.buven.barOMS.mapper;

import com.buven.barOMS.dto.ProductRequest;
import com.buven.barOMS.dto.ProductResponse;
import com.buven.barOMS.dto.ProductUpdateRequest;
import com.buven.barOMS.entity.Category;
import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.UnitOfPrice;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = OwnerNameMapper.class)
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(ProductRequest request);

    @Mapping(target = "ownerId", source = "ownerId", qualifiedByName = "ownerName")
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryLabel")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryColor", source = "category", qualifiedByName = "categoryColor")
    @Mapping(target = "unitOfPrice", source = "unitOfPrice", qualifiedByName = "unitLabel")
    ProductResponse toResponse(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", ignore = true)
    @Mapping(target = "sku", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "unitOfPrice", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateProductFromRequest(ProductUpdateRequest request, @MappingTarget Product product);

    default UnitOfPrice mapUnitOfPrice(String label) {
        return UnitOfPrice.fromLabel(label);
    }

    @Named("categoryLabel")
    default String categoryLabel(Category category) {
        return category.getName();
    }

    @Named("categoryColor")
    default String categoryColor(Category category) {
        return category.getColor();
    }

    @Named("unitLabel")
    default String unitLabel(UnitOfPrice unitOfPrice) {
        return unitOfPrice.getUnitLabel();
    }
}
