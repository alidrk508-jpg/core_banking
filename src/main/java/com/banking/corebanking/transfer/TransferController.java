package com.banking.corebanking.transfer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v2/transfers")
@Tag(name = "Transfers V2", description = "Virements entre comptes (V2)")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Effectuer un virement entre deux comptes",
            description = "Idempotency-Key obligatoire. Même clé + même corps → résultat initial. Même clé + corps différent → 409.")
    public TransferResponse createTransfer(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
        return transferService.createTransfer(idempotencyKey, request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un virement par son identifiant")
    public TransferResponse findById(@PathVariable UUID id) {
        return transferService.findById(id);
    }
}
