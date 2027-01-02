package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartaoRequestDTO(
        @NotNull(message = "é obrigatório.") @Positive(message = "deve ser maior que zero.") Long contaId,
        @Min(value = 1000, message = "deve ter pelo menos 4 dígitos.")
        @Max(value = 9999, message = "deve ter no máximo 4 dígitos.") int senha
) {
}
