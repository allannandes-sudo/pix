package com.pix.transfer.pix.web.controller;

import com.pix.transfer.pix.application.service.TransferService;
import com.pix.transfer.pix.application.service.WebhookService;
import com.pix.transfer.pix.domain.entity.Transfer;
import com.pix.transfer.pix.web.dto.TransferRequest;
import com.pix.transfer.pix.web.dto.WebhookEventRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/pix")
@RequiredArgsConstructor
@Tag(name = "PIX", description = "Endpoints para operações PIX")
public class PixController {

    private final TransferService transferService;
    private final WebhookService webhookService;

    @PostMapping("/transfers")
    @Operation(
            summary = "Criar transferência PIX",
            description = "Cria uma nova transferência PIX entre carteiras"
    )
    @ApiResponse(responseCode = "201", description = "Transferência criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Requisição inválida")
    public ResponseEntity<Map<String, String>> createTransfer(
            @Parameter(description = "Chave de idempotência", required = true)
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody TransferRequest req) {

        Transfer transfer = transferService.createTransfer(
                req.getFromWalletId().toString(),
                req.getToPixKey(),
                req.getAmount(),
                idempotencyKey
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "endToEndId", transfer.getEndToEndId(),
                        "status", transfer.getStatus().name()
                ));
    }

    @PostMapping("/webhook")
    @Operation(
            summary = "Receber webhook",
            description = "Endpoint para receber notificações de eventos PIX"
    )
    @ApiResponse(responseCode = "200", description = "Webhook processado com sucesso")
    public ResponseEntity<Void> receiveWebhook(@Valid @RequestBody WebhookEventRequest req) {
        webhookService.processWebhookEvent(req.getEventId(), req.getEndToEndId(), req.getEventType());
        return ResponseEntity.ok().build();
    }
}