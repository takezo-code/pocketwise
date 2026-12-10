package com.portfolio.pocketwise.piggybank;

import com.portfolio.pocketwise.piggybank.dto.MovementRequest;
import com.portfolio.pocketwise.piggybank.dto.MovementResponse;
import com.portfolio.pocketwise.piggybank.dto.PiggyBankRequest;
import com.portfolio.pocketwise.piggybank.dto.PiggyBankResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/piggy-banks")
@Tag(name = "Piggy banks", description = "Savings goals that set money apart from the available balance")
public class PiggyBankController {

    private final PiggyBankService service;

    public PiggyBankController(PiggyBankService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List piggy banks with their progress")
    public List<PiggyBankResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a piggy bank by id")
    public PiggyBankResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/movements")
    @Operation(summary = "Deposits and withdrawals of a piggy bank, newest first")
    public List<MovementResponse> movements(@PathVariable Long id) {
        return service.movements(id);
    }

    @PostMapping
    @Operation(summary = "Create a piggy bank")
    public ResponseEntity<PiggyBankResponse> create(@RequestBody @Valid PiggyBankRequest request) {
        PiggyBankResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a piggy bank")
    public PiggyBankResponse update(@PathVariable Long id, @RequestBody @Valid PiggyBankRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an empty piggy bank")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/movements")
    @Operation(summary = "Deposit into or withdraw from a piggy bank")
    public PiggyBankResponse move(@PathVariable Long id, @RequestBody @Valid MovementRequest request) {
        return service.move(id, request);
    }
}
