package com.pix.transfer.pix.web.controller;

import com.pix.transfer.pix.application.service.WalletService;
import com.pix.transfer.pix.domain.entity.PixKey;
import com.pix.transfer.pix.domain.entity.Wallet;
import com.pix.transfer.pix.web.dto.CreateWalletRequest;
import com.pix.transfer.pix.web.dto.MoneyRequest;
import com.pix.transfer.pix.web.dto.RegisterPixKeyRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
@Tag(name = "Wallets", description = "Gerenciamento de carteiras e chaves PIX")
public class WalletController {

    private final WalletService walletService;

    @PostMapping
    @Operation(summary = "Criar carteira", description = "Cria uma nova carteira")
    @ApiResponse(responseCode = "201", description = "Carteira criada com sucesso")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateWalletRequest req) {
        Wallet w = walletService.createWallet(req.getOwnerName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", w.getId(),
                        "ownerName", w.getOwnerName()
                ));
    }

    @PostMapping("/{id}/pix-keys")
    @Operation(summary = "Registrar chave PIX", description = "Registra uma nova chave PIX para a carteira")
    @ApiResponse(responseCode = "201", description = "Chave PIX registrada com sucesso")
    public ResponseEntity<Map<String, Object>> registerPixKey(
            @Parameter(description = "ID da carteira") @PathVariable("id") UUID walletId,
            @Valid @RequestBody RegisterPixKeyRequest req) {
        PixKey k = walletService.registerPixKey(walletId.toString(), req.getType(), req.getKeyValue());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "id", k.getId(),
                        "walletId", k.getWalletId(),
                        "type", k.getType().name(),
                        "keyValue", k.getKeyValue()
                ));
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Consultar saldo", description = "Consulta o saldo atual ou histórico da carteira")
    @ApiResponse(responseCode = "200", description = "Saldo consultado com sucesso")
    public ResponseEntity<Map<String, BigDecimal>> balance(
            @Parameter(description = "ID da carteira") @PathVariable("id") UUID walletId,
            @Parameter(description = "Data/hora para consulta histórica")
            @RequestParam(value = "at", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime at) {
        BigDecimal value = (at == null)
                ? walletService.getCurrentBalance(walletId.toString())
                : walletService.getHistoricalBalance(walletId.toString(), at);
        return ResponseEntity.ok(Map.of("balance", value));
    }

    @PostMapping("/{id}/deposit")
    @Operation(summary = "Depositar", description = "Deposita um valor na carteira")
    @ApiResponse(responseCode = "202", description = "Depósito aceito")
    public ResponseEntity<Void> deposit(
            @Parameter(description = "ID da carteira") @PathVariable("id") UUID walletId,
            @Valid @RequestBody MoneyRequest req) {
        walletService.deposit(walletId.toString(), req.getAmount(), null);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @PostMapping("/{id}/withdraw")
    @Operation(summary = "Sacar", description = "Saca um valor da carteira")
    @ApiResponse(responseCode = "202", description = "Saque aceito")
    public ResponseEntity<Void> withdraw(
            @Parameter(description = "ID da carteira") @PathVariable("id") UUID walletId,
            @Valid @RequestBody MoneyRequest req) {
        walletService.withdraw(walletId.toString(), req.getAmount(), null);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}