package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ContaCriacaoDTO(
        @NotNull(message = "é obrigatório.") @Positive(message = "deve ser maior que zero.") Long clienteId
) {
}
