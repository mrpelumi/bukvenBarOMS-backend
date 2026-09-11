package com.buven.barOMS.repository;

import com.buven.barOMS.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByCreatedAtDesc();

    Optional<Expense> findByExpenseNumberIgnoreCase(String expenseNumber);
}
