package com.portfolio.pocketwise.category;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByType(CategoryType type, Sort sort);

    boolean existsByNameIgnoreCaseAndType(String name, CategoryType type);

    boolean existsByNameIgnoreCaseAndTypeAndIdNot(String name, CategoryType type, Long id);
}
