package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaCorrente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaPoupanca;

import java.math.BigDecimal;

public record ContaRespostaDTO(long numeroConta, BigDecimal saldo, String tipoConta,
                               BigDecimal taxaManutencaoMensal, BigDecimal taxaRendimentoAnual) {
    public static ContaRespostaDTO de(Conta conta) {
        String tipo = conta instanceof ContaCorrente ? "corrente"
                : conta instanceof ContaPoupanca ? "poupanca" : "conta";
        BigDecimal taxaManutencao = conta instanceof ContaCorrente corrente
                ? corrente.getTaxaManutencaoMensal() : null;
        BigDecimal taxaRendimento = conta instanceof ContaPoupanca poupanca
                ? poupanca.getTaxaRendimentoAnual() : null;
        return new ContaRespostaDTO(conta.getNumeroConta(), conta.getSaldo(), tipo,
                taxaManutencao, taxaRendimento);
    }
}
