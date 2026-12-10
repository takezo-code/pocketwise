package com.portfolio.pocketwise.budget;

import com.portfolio.pocketwise.budget.dto.BudgetPresetResponse;
import com.portfolio.pocketwise.budget.dto.BudgetSettingsRequest;
import com.portfolio.pocketwise.budget.dto.BudgetSettingsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/budget")
@Tag(name = "Budget", description = "Budget presets and the onboarding settings")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    @GetMapping("/presets")
    @Operation(summary = "List the budget presets, such as 50/30/20")
    public List<BudgetPresetResponse> presets() {
        return service.presets();
    }

    @GetMapping("/settings")
    @Operation(summary = "Current monthly income, initial balance and budget plan")
    public BudgetSettingsResponse settings() {
        return service.settings();
    }

    @PutMapping("/settings")
    @Operation(summary = "Save the onboarding answers: income, initial balance and budget plan")
    public BudgetSettingsResponse save(@RequestBody @Valid BudgetSettingsRequest request) {
        return service.save(request);
    }
}
