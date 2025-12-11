package com.pix.transfer.pix.web.dto;

import com.pix.transfer.pix.domain.enuns.PixKeyType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Requisição para registrar uma chave PIX")
public class RegisterPixKeyRequest {

    @NotNull
    @Schema(
        description = "Tipo da chave PIX",
        example = "EMAIL",
        required = true
    )
    private PixKeyType type;

    @NotBlank
    @Schema(
        description = "Valor da chave PIX",
        example = "joao@example.com",
        required = true
    )
    private String keyValue;
}