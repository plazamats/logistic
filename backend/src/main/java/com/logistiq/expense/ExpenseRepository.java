package com.logistiq.expense;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    Page<Expense> findByOrganisationIdOrderByExpenseDateDesc(UUID organisationId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.organisationId = :orgId")
    BigDecimal sumByOrganisation(@Param("orgId") UUID orgId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.organisationId = :orgId AND e.category = :category")
    BigDecimal sumByOrganisationAndCategory(@Param("orgId") UUID orgId, @Param("category") String category);
}
