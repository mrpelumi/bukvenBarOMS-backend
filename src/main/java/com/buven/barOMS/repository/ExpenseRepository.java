package com.buven.barOMS.repository;

import com.buven.barOMS.entity.Expense;
import com.buven.barOMS.entity.ExpenseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByCreatedAtDesc();

    Page<Expense> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Optional<Expense> findByExpenseNumberIgnoreCase(String expenseNumber);

    @Query("""
            select coalesce(sum(e.amount), 0)
            from Expense e
            where e.expenseDate >= :start
              and e.expenseDate < :end
            """)
    BigDecimal sumAmountBetween(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    @Query("""
            select coalesce(sum(e.amount), 0)
            from Expense e
            where e.status = :status
              and e.expenseDate >= :start
              and e.expenseDate < :end
            """)
    BigDecimal sumAmountByStatusBetween(
            @Param("status") ExpenseStatus status,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    @Query("""
            select count(e)
            from Expense e
            where e.status = :status
              and e.expenseDate >= :start
              and e.expenseDate < :end
            """)
    Long countByStatusBetween(
            @Param("status") ExpenseStatus status,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    Long countByStatus(ExpenseStatus status);
}
