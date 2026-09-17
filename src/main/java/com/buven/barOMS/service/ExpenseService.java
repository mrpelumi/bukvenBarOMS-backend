package com.buven.barOMS.service;

import com.buven.barOMS.dto.ExpenseRequest;
import com.buven.barOMS.dto.ExpenseResponse;
import com.buven.barOMS.dto.ExpenseStatusUpdateRequest;
import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.entity.Expense;
import com.buven.barOMS.entity.ExpenseStatus;
import com.buven.barOMS.mapper.ExpenseMapper;
import com.buven.barOMS.repository.ExpenseRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;
    private final CurrentUserService currentUserService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            ExpenseMapper expenseMapper,
            CurrentUserService currentUserService
    ) {
        this.expenseRepository = expenseRepository;
        this.expenseMapper = expenseMapper;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ExpenseResponse> getExpenses(int page) {
        return PaginatedResponse.from(expenseRepository.findAllByOrderByCreatedAtDesc(pageable(page))
                .map(expenseMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseByNumber(String expenseNumber) {
        return expenseMapper.toResponse(findExpenseByNumber(expenseNumber));
    }

    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request, String authorizationHeader) {
        Expense expense = expenseMapper.toEntity(request);
        expense.setOwnerId(currentUserService.currentUser(authorizationHeader).ownerId());

        return expenseMapper.toResponse(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse updateExpenseStatusByNumber(String expenseNumber, ExpenseStatusUpdateRequest request) {
        Expense expense = findExpenseByNumber(expenseNumber);

        expense.setStatus(ExpenseStatus.fromValue(request.status()));

        return expenseMapper.toResponse(expenseRepository.save(expense));
    }

    private Expense findExpenseByNumber(String expenseNumber) {
        return expenseRepository.findByExpenseNumberIgnoreCase(expenseNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found: " + expenseNumber));
    }

    private PageRequest pageable(int page) {
        return PageRequest.of(Math.max(page, 0), 10);
    }
}
