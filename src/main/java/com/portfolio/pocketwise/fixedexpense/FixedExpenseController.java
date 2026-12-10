package com.portfolio.pocketwise.fixedexpense;

import com.portfolio.pocketwise.entry.dto.EntryResponse;
import com.portfolio.pocketwise.fixedexpense.dto.FixedExpenseRequest;
import com.portfolio.pocketwise.fixedexpense.dto.FixedExpenseResponse;
import com.portfolio.pocketwise.fixedexpense.dto.MonthlyFixedExpense;
import com.portfolio.pocketwise.fixedexpense.dto.PaymentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/fixed-expenses")
@Tag(name = "Fixed expenses", description = "Bills that repeat every month, such as rent and utilities")
public class FixedExpenseController {

    private final FixedExpenseService service;

    public FixedExpenseController(FixedExpenseService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List fixed expenses by due day")
    public List<FixedExpenseResponse> list() {
        return service.list();
    }

    @GetMapping("/month")
    @Operation(summary = "Fixed expenses of a month with their payment status (defaults to the current month)")
    public List<MonthlyFixedExpense> month(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return service.month(month);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a fixed expense by id")
    public FixedExpenseResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a fixed expense")
    public ResponseEntity<FixedExpenseResponse> create(@RequestBody @Valid FixedExpenseRequest request) {
        FixedExpenseResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a fixed expense")
    public FixedExpenseResponse update(@PathVariable Long id, @RequestBody @Valid FixedExpenseRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a fixed expense (past payments stay as entries)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Confirm the payment of a month, creating an expense entry with the real amount")
    public EntryResponse pay(@PathVariable Long id, @RequestBody @Valid PaymentRequest request) {
        return service.pay(id, request);
    }
}
