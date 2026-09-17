package com.buven.barOMS.controller;

import com.buven.barOMS.dto.ExpenseKpiValuesResponse;
import com.buven.barOMS.dto.ExpenseRequest;
import com.buven.barOMS.dto.ExpenseResponse;
import com.buven.barOMS.dto.ExpenseStatusUpdateRequest;
import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.service.ExpenseKpiService;
import com.buven.barOMS.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {
    private final ExpenseKpiService expenseKpiService;
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseKpiService expenseKpiService, ExpenseService expenseService) {
        this.expenseKpiService = expenseKpiService;
        this.expenseService = expenseService;
    }

    @GetMapping
    public PaginatedResponse<ExpenseResponse> getExpenses(@RequestParam(defaultValue = "0") int page) {
        return expenseService.getExpenses(page);
    }

    @GetMapping("/kpis")
    public ExpenseKpiValuesResponse getExpenseKpis() {
        return expenseKpiService.getExpenseKpis();
    }

    @GetMapping("/{expenseNumber}")
    public ExpenseResponse getExpenseByNumber(@PathVariable String expenseNumber) {
        return expenseService.getExpenseByNumber(expenseNumber);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse createExpense(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody ExpenseRequest request
    ) {
        return expenseService.createExpense(request, authorizationHeader);
    }

    @PatchMapping("/{expenseNumber}/status")
    public ExpenseResponse updateExpenseStatusByNumber(
            @PathVariable String expenseNumber,
            @Valid @RequestBody ExpenseStatusUpdateRequest request
    ) {
        return expenseService.updateExpenseStatusByNumber(expenseNumber, request);
    }
}
