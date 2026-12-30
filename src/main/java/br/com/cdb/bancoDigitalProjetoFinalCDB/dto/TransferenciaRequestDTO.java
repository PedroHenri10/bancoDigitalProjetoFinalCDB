package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransferenciaRequestDTO(
        @NotNull(message = "é obrigatório.") @Positive(message = "deve ser maior que zero.") Long origemId,
        @NotNull(message = "é obrigatório.") @Positive(message = "deve ser maior que zero.") Long destinoId,
        @NotNull(message = "é obrigatório.")
        @DecimalMin(value = "0.01", message = "deve ser maior ou igual a 0.01.")
        @Digits(integer = 17, fraction = 2, message = "deve ter até 17 dígitos inteiros e 2 decimais.")
        BigDecimal valor,
        @NotBlank(message = "é obrigatório.") @Size(max = 255, message = "deve ter até 255 caracteres.")
        String descricao
) {
}
