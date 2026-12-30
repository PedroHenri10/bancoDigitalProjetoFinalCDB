package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Transferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusTransferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoTransferencia;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferenciaRespostaDTO(
        Long id,
        BigDecimal valor,
        LocalDateTime dataHora,
        String descricao,
        TipoTransferencia tipo,
        StatusTransferencia status,
        Long contaOrigem,
        Long contaDestino
) {
    public static TransferenciaRespostaDTO de(Transferencia transferencia) {
        return new TransferenciaRespostaDTO(transferencia.getId(), transferencia.getValor(),
                transferencia.getDataHora(), transferencia.getDescricao(), transferencia.getTipo(),
                transferencia.getStatus(), transferencia.getContaOrigem().getNumeroConta(),
                transferencia.getContaDestino().getNumeroConta());
    }
}
