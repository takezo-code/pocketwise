package com.portfolio.pocketwise.piggybank;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PiggyBankMovementRepository extends JpaRepository<PiggyBankMovement, Long> {

    String SIGNED_AMOUNT = "case when m.type = com.portfolio.pocketwise.piggybank.MovementType.DEPOSIT "
            + "then m.amount else -m.amount end";

    List<PiggyBankMovement> findByPiggyBankIdOrderByDateDescIdDesc(Long piggyBankId);

    @Query("select coalesce(sum(" + SIGNED_AMOUNT + "), 0) from PiggyBankMovement m where m.piggyBank.id = :id")
    BigDecimal savedIn(@Param("id") Long piggyBankId);

    @Query("select m.piggyBank.id as piggyBankId, sum(" + SIGNED_AMOUNT + ") as saved "
            + "from PiggyBankMovement m group by m.piggyBank.id")
    List<SavedAmount> savedByPiggyBank();

    @Query("select coalesce(sum(" + SIGNED_AMOUNT + "), 0) from PiggyBankMovement m")
    BigDecimal totalSaved();

    @Query("select coalesce(sum(" + SIGNED_AMOUNT + "), 0) from PiggyBankMovement m "
            + "where m.date between :from and :to")
    BigDecimal netSavedBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    interface SavedAmount {
        Long getPiggyBankId();

        BigDecimal getSaved();
    }
}
