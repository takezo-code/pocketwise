package com.portfolio.pocketwise.budget;

import com.portfolio.pocketwise.budget.dto.BudgetPresetResponse;
import com.portfolio.pocketwise.budget.dto.BudgetSettingsRequest;
import com.portfolio.pocketwise.budget.dto.BudgetSettingsResponse;
import com.portfolio.pocketwise.shared.exception.InvalidRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class BudgetService {

    private final BudgetSettingsRepository repository;

    public BudgetService(BudgetSettingsRepository repository) {
        this.repository = repository;
    }

    public List<BudgetPresetResponse> presets() {
        return Arrays.stream(BudgetPreset.values()).map(BudgetPresetResponse::from).toList();
    }

    public BudgetSettingsResponse settings() {
        return BudgetSettingsResponse.from(current());
    }

    public BudgetSettings current() {
        return repository.findById(BudgetSettings.SINGLETON_ID)
                .orElseThrow(() -> new IllegalStateException("Budget settings row is missing"));
    }

    @Transactional
    public BudgetSettingsResponse save(BudgetSettingsRequest request) {
        BudgetSettings settings = current();
        settings.completeOnboarding(request.monthlyIncome(), request.initialBalance(),
                request.preset(), planFor(request));
        return BudgetSettingsResponse.from(settings);
    }

    private static BudgetPlan planFor(BudgetSettingsRequest request) {
        return request.preset().plan().orElseGet(() -> customPlan(request));
    }

    private static BudgetPlan customPlan(BudgetSettingsRequest request) {
        boolean incomplete = Stream.of(request.needsPercent(), request.wantsPercent(), request.savingsPercent())
                .anyMatch(percent -> percent == null);
        if (incomplete) {
            throw new InvalidRequestException(
                    "Um plano personalizado precisa de needsPercent, wantsPercent e savingsPercent");
        }
        return new BudgetPlan(request.needsPercent(), request.wantsPercent(), request.savingsPercent());
    }
}
