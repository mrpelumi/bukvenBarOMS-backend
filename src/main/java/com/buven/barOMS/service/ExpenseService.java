package com.buven.barOMS.service;

import com.buven.barOMS.dto.ExpenseRequest;
import com.buven.barOMS.dto.ExpenseResponse;
import com.buven.barOMS.dto.ExpenseStatusUpdateRequest;
import com.buven.barOMS.entity.Expense;
import com.buven.barOMS.entity.ExpenseStatus;
import com.buven.barOMS.mapper.ExpenseMapper;
import com.buven.barOMS.repository.ExpenseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ExpenseMapper expenseMapper;

    public ExpenseService(ExpenseRepository expenseRepository, ExpenseMapper expenseMapper) {
        this.expenseRepository = expenseRepository;
        this.expenseMapper = expenseMapper;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses() {
        return expenseRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseByNumber(String expenseNumber) {
        return expenseMapper.toResponse(findExpenseByNumber(expenseNumber));
    }

    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request) {
        Expense expense = expenseMapper.toEntity(request);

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
}
