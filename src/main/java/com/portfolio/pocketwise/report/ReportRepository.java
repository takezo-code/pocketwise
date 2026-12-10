package com.portfolio.pocketwise.report;

import com.portfolio.pocketwise.entry.Entry;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReportRepository extends Repository<Entry, Long> {

    @Query("""
            select new com.portfolio.pocketwise.report.CategoryTotal(c.id, c.name, c.budgetGroup, sum(e.amount))
            from Entry e
            join e.category c
            where c.type = com.portfolio.pocketwise.category.CategoryType.EXPENSE
              and e.date between :from and :to
            group by c.id, c.name, c.budgetGroup
            order by sum(e.amount) desc, c.name
            """)
    List<CategoryTotal> expensesByCategory(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
