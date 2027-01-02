package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(
        @NotBlank(message = "é obrigatório.")
        @Size(min = 2, max = 100, message = "deve ter entre 2 e 100 caracteres.")
        @Pattern(regexp = "[A-Za-zÀ-ÿ ]+", message = "deve conter somente letras e espaços.")
        String nome,
        @NotBlank(message = "é obrigatório.")
        @Pattern(regexp = "\\d{11}", message = "deve conter 11 dígitos.")
        String cpf,
        @NotNull(message = "é obrigatório.") @Past(message = "deve estar no passado.")
        LocalDate dataNasc,
        @NotBlank(message = "é obrigatório.") @Size(max = 150, message = "deve ter até 150 caracteres.")
        String rua,
        @Positive(message = "deve ser maior que zero.")
        int numero,
        @NotBlank(message = "é obrigatório.") @Size(max = 2, message = "deve ter até 2 caracteres.")
        String estado,
        @NotBlank(message = "é obrigatório.") @Size(max = 100, message = "deve ter até 100 caracteres.")
        String cidade,
        @NotBlank(message = "é obrigatório.")
        @Pattern(regexp = "\\d{5}-\\d{3}", message = "deve seguir o formato 00000-000.")
        String cep,
        @Size(max = 72, message = "deve ter até 72 caracteres.")
        String senha
) {
}
