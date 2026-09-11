package com.buven.barOMS.controller;

import com.buven.barOMS.dto.ExpenseRequest;
import com.buven.barOMS.dto.ExpenseResponse;
import com.buven.barOMS.dto.ExpenseStatusUpdateRequest;
import com.buven.barOMS.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public List<ExpenseResponse> getExpenses() {
        return expenseService.getExpenses();
    }

    @GetMapping("/{expenseNumber}")
    public ExpenseResponse getExpenseByNumber(@PathVariable String expenseNumber) {
        return expenseService.getExpenseByNumber(expenseNumber);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse createExpense(@Valid @RequestBody ExpenseRequest request) {
        return expenseService.createExpense(request);
    }

    @PatchMapping("/{expenseNumber}/status")
    public ExpenseResponse updateExpenseStatusByNumber(
            @PathVariable String expenseNumber,
            @Valid @RequestBody ExpenseStatusUpdateRequest request
    ) {
        return expenseService.updateExpenseStatusByNumber(expenseNumber, request);
    }
}
