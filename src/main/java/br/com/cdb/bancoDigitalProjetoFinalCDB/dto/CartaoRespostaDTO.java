package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoCredito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoDebito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CartaoRespostaDTO(
        Long numeroCartao,
        TipoCartao tipo,
        StatusCartao status,
        Long numeroConta,
        BigDecimal faturaAtual,
        BigDecimal limiteCredito,
        BigDecimal limiteDiario,
        BigDecimal gastosMensais,
        BigDecimal taxaUtilizacao,
        BigDecimal valorGastoHoje,
        LocalDate dataUltimoGasto
) {
    public static CartaoRespostaDTO de(Cartao cartao) {
        BigDecimal limiteCredito = null;
        BigDecimal limiteDiario = null;
        BigDecimal gastosMensais = null;
        BigDecimal taxaUtilizacao = null;
        BigDecimal valorGastoHoje = null;
        LocalDate dataUltimoGasto = null;

        if (cartao instanceof CartaoCredito credito) {
            limiteCredito = credito.getLimiteCredito();
            gastosMensais = credito.getGastosMensais();
            taxaUtilizacao = credito.getTaxaUtilizacao();
        } else if (cartao instanceof CartaoDebito debito) {
            limiteDiario = debito.getLimiteDiario();
            valorGastoHoje = debito.getValorGastoHoje();
            dataUltimoGasto = debito.getDataUltimoGasto();
        }

        Long numeroConta = cartao.getConta() == null ? null : cartao.getConta().getNumeroConta();
        return new CartaoRespostaDTO(cartao.getNumeroCartao(), cartao.getTipo(), cartao.getStatus(),
                numeroConta, cartao.getFaturaAtual(), limiteCredito, limiteDiario, gastosMensais,
                taxaUtilizacao, valorGastoHoje, dataUltimoGasto);
    }
}
