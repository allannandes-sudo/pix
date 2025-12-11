package com.pix.transfer.pix.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Schema(description = "Requisição para operações monetárias (depósito/saque)")
public class MoneyRequest {

    @NotNull
    @DecimalMin(value = "0.01")
    @Digits(integer = 17, fraction = 2)
    @Schema(
        description = "Valor da operação em reais",
        example = "100.50",
        minimum = "0.01",
        required = true
    )
    private BigDecimal amount;
}