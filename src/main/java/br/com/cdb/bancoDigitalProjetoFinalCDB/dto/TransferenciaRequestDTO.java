package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import java.math.BigDecimal;

public record TransferenciaRequestDTO(Long origemId, Long destinoId, BigDecimal valor, String descricao) {
}
