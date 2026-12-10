package com.portfolio.pocketwise.piggybank;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PiggyBankRepository extends JpaRepository<PiggyBank, Long> {

    List<PiggyBank> findAll(Sort sort);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
