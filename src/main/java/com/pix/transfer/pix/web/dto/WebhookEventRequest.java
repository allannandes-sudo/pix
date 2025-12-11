package com.pix.transfer.pix.web.dto;

import com.pix.transfer.pix.domain.enuns.EventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Requisição de evento webhook do BACEN")
public class WebhookEventRequest {

    @NotBlank
    @Schema(
        description = "ID único do evento",
        example = "evt-123456",
        required = true
    )
    private String eventId;

    @NotBlank
    @Schema(
        description = "Identificador end-to-end da transação PIX",
        example = "E12345678202301011200123456789",
        required = true
    )
    private String endToEndId;

    @NotNull
    @Schema(
        description = "Tipo do evento",
        example = "TRANSFER_COMPLETED",
        required = true
    )
    private EventType eventType;

    @NotNull
    @Schema(
        description = "Data e hora de ocorrência do evento",
        example = "2025-01-01T12:00:00-03:00",
        required = true
    )
    private OffsetDateTime occurredAt;
}