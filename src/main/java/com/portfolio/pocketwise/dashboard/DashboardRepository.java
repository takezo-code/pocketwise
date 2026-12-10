package com.portfolio.pocketwise.dashboard;

import com.portfolio.pocketwise.entry.Entry;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DashboardRepository extends Repository<Entry, Long> {

    @Query("""
            select new com.portfolio.pocketwise.dashboard.MonthTotal(
                extract(year from e.date), extract(month from e.date), c.type, sum(e.amount))
            from Entry e
            join e.category c
            where e.date between :from and :to
            group by extract(year from e.date), extract(month from e.date), c.type
            """)
    List<MonthTotal> totalsByMonth(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
