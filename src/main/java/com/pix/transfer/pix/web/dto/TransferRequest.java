package com.pix.transfer.pix.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Requisição para criar uma transferência PIX")
public class TransferRequest {

    @NotNull
    @Schema(
        description = "ID da carteira de origem",
        example = "123e4567-e89b-12d3-a456-426614174000",
        required = true
    )
    private UUID fromWalletId;

    @NotNull
    @Schema(
        description = "Chave PIX da carteira de destino",
        example = "joao@example.com",
        required = true
    )
    private String toPixKey;

    @NotNull
    @Positive
    @Schema(
        description = "Valor da transferência em reais",
        example = "50.00",
        minimum = "0.01",
        required = true
    )
    private BigDecimal amount;
}