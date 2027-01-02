package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CartaoSenhaRequestDTO(
        @Min(value = 1000, message = "deve ter pelo menos 4 dígitos.")
        @Max(value = 9999, message = "deve ter no máximo 4 dígitos.") int novaSenha
) {
}
