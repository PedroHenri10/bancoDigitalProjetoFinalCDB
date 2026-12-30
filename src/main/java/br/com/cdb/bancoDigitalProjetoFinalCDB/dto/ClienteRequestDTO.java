package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import java.time.LocalDate;

public record ClienteRequestDTO(
        String nome,
        String cpf,
        LocalDate dataNasc,
        String rua,
        int numero,
        String estado,
        String cidade,
        String cep,
        String senha
) {
}
