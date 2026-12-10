package com.portfolio.pocketwise.fixedexpense;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FixedExpenseRepository extends JpaRepository<FixedExpense, Long> {

    @Query("select f from FixedExpense f join fetch f.category order by f.dueDay, f.name")
    List<FixedExpense> findAllWithCategory();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsByCategoryId(Long categoryId);
}
