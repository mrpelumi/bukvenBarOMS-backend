package com.buven.barOMS.mapper;

import com.buven.barOMS.dto.ExpenseRequest;
import com.buven.barOMS.dto.ExpenseResponse;
import com.buven.barOMS.entity.Expense;
import com.buven.barOMS.entity.ExpenseCategory;
import com.buven.barOMS.entity.ExpenseStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = OwnerNameMapper.class)
public interface ExpenseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expenseNumber", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryFromLabel")
    @Mapping(target = "requester", source = "requester", qualifiedByName = "trim")
    @Mapping(target = "description", source = "description", qualifiedByName = "trim")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusFromValue")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Expense toEntity(ExpenseRequest request);

    @Mapping(target = "id", source = "expenseNumber")
    @Mapping(target = "expenseNumber", source = "expenseNumber")
    @Mapping(target = "ownerId", source = "ownerId", qualifiedByName = "ownerName")
    @Mapping(target = "category", source = "category", qualifiedByName = "categoryLabel")
    @Mapping(target = "status", source = "status", qualifiedByName = "statusValue")
    ExpenseResponse toResponse(Expense expense);

    @Named("categoryFromLabel")
    default ExpenseCategory categoryFromLabel(String label) {
        return ExpenseCategory.fromLabel(label);
    }

    @Named("statusFromValue")
    default ExpenseStatus statusFromValue(String value) {
        return ExpenseStatus.fromValue(value);
    }

    @Named("categoryLabel")
    default String categoryLabel(ExpenseCategory category) {
        return category.getLabel();
    }

    @Named("statusValue")
    default String statusValue(ExpenseStatus status) {
        return status.name();
    }

    @Named("trim")
    default String trim(String value) {
        return value == null ? null : value.trim();
    }
}
