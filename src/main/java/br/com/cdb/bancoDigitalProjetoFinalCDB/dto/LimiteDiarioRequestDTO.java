package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LimiteDiarioRequestDTO(
        @NotNull(message = "é obrigatório.")
        @DecimalMin(value = "0.01", message = "deve ser maior ou igual a 0.01.")
        @Digits(integer = 17, fraction = 2, message = "deve ter até 17 dígitos inteiros e 2 decimais.")
        BigDecimal novoLimite
) {
}
