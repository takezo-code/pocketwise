package com.portfolio.pocketwise.piggybank;

import com.portfolio.pocketwise.balance.BalanceService;
import com.portfolio.pocketwise.piggybank.PiggyBankMovementRepository.SavedAmount;
import com.portfolio.pocketwise.piggybank.dto.MovementRequest;
import com.portfolio.pocketwise.piggybank.dto.MovementResponse;
import com.portfolio.pocketwise.piggybank.dto.PiggyBankRequest;
import com.portfolio.pocketwise.piggybank.dto.PiggyBankResponse;
import com.portfolio.pocketwise.shared.exception.BusinessRuleException;
import com.portfolio.pocketwise.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PiggyBankService {

    private final PiggyBankRepository repository;
    private final PiggyBankMovementRepository movementRepository;
    private final BalanceService balanceService;
    private final Clock clock;

    public PiggyBankService(PiggyBankRepository repository, PiggyBankMovementRepository movementRepository,
                            BalanceService balanceService, Clock clock) {
        this.repository = repository;
        this.movementRepository = movementRepository;
        this.balanceService = balanceService;
        this.clock = clock;
    }

    public List<PiggyBankResponse> list() {
        Map<Long, BigDecimal> saved = movementRepository.savedByPiggyBank().stream()
                .collect(Collectors.toMap(SavedAmount::getPiggyBankId, SavedAmount::getSaved));
        LocalDate today = LocalDate.now(clock);
        return repository.findAll(Sort.by("name")).stream()
                .map(piggyBank -> PiggyBankResponse.of(piggyBank,
                        saved.getOrDefault(piggyBank.getId(), BigDecimal.ZERO), today))
                .toList();
    }

    public PiggyBankResponse findById(Long id) {
        return response(findEntity(id));
    }

    public List<MovementResponse> movements(Long id) {
        findEntity(id);
        return movementRepository.findByPiggyBankIdOrderByDateDescIdDesc(id).stream()
                .map(MovementResponse::from)
                .toList();
    }

    @Transactional
    public PiggyBankResponse create(PiggyBankRequest request) {
        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw duplicateName(request);
        }
        PiggyBank piggyBank = repository.save(
                new PiggyBank(request.name(), request.targetAmount(), request.targetDate()));
        return response(piggyBank);
    }

    @Transactional
    public PiggyBankResponse update(Long id, PiggyBankRequest request) {
        PiggyBank piggyBank = findEntity(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw duplicateName(request);
        }
        piggyBank.update(request.name(), request.targetAmount(), request.targetDate());
        return response(piggyBank);
    }

    @Transactional
    public void delete(Long id) {
        PiggyBank piggyBank = findEntity(id);
        if (movementRepository.savedIn(id).signum() > 0) {
            throw new BusinessRuleException(
                    "Withdraw the money from '%s' before deleting it".formatted(piggyBank.getName()));
        }
        repository.delete(piggyBank);
    }

    @Transactional
    public PiggyBankResponse move(Long id, MovementRequest request) {
        PiggyBank piggyBank = findEntity(id);
        if (request.type() == MovementType.DEPOSIT && request.amount().compareTo(balanceService.available()) > 0) {
            throw new BusinessRuleException("Not enough available balance for this deposit");
        }
        if (request.type() == MovementType.WITHDRAWAL
                && request.amount().compareTo(movementRepository.savedIn(id)) > 0) {
            throw new BusinessRuleException(
                    "'%s' does not have enough money for this withdrawal".formatted(piggyBank.getName()));
        }
        LocalDate date = request.date() != null ? request.date() : LocalDate.now(clock);
        movementRepository.save(new PiggyBankMovement(piggyBank, request.type(), request.amount(), date));
        return response(piggyBank);
    }

    private PiggyBankResponse response(PiggyBank piggyBank) {
        BigDecimal saved = piggyBank.getId() == null ? BigDecimal.ZERO : movementRepository.savedIn(piggyBank.getId());
        return PiggyBankResponse.of(piggyBank, saved, LocalDate.now(clock));
    }

    private PiggyBank findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Piggy bank", id));
    }

    private static BusinessRuleException duplicateName(PiggyBankRequest request) {
        return new BusinessRuleException("A piggy bank named '%s' already exists".formatted(request.name().trim()));
    }
}
