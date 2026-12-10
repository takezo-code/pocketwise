package com.portfolio.pocketwise.entry;

import com.portfolio.pocketwise.category.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EntryRepository extends JpaRepository<Entry, Long> {

    @Query("""
            select e from Entry e
            join fetch e.category c
            where e.date between :from and :to
              and (:categoryId is null or c.id = :categoryId)
              and (:type is null or c.type = :type)
            order by e.date desc, e.id desc
            """)
    List<Entry> search(@Param("from") LocalDate from,
                       @Param("to") LocalDate to,
                       @Param("categoryId") Long categoryId,
                       @Param("type") CategoryType type);

    boolean existsByCategoryId(Long categoryId);

    List<Entry> findByReferenceMonthAndFixedExpenseIdIsNotNull(LocalDate referenceMonth);

    boolean existsByFixedExpenseIdAndReferenceMonth(Long fixedExpenseId, LocalDate referenceMonth);
}
