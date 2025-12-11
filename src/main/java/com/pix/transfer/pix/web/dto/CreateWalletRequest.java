package com.pix.transfer.pix.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Requisição para criar uma nova carteira")
public class CreateWalletRequest {

    @NotBlank
    @Schema(description = "Nome do proprietário da carteira", example = "João Silva", required = true)
    private String ownerName;
}