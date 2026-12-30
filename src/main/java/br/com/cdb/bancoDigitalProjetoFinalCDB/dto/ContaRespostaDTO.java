package br.com.cdb.bancoDigitalProjetoFinalCDB.dto;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaCorrente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaPoupanca;

public record ContaRespostaDTO(long numeroConta, double saldo, String tipoConta,
                               Double taxaManutencaoMensal, Double taxaRendimentoAnual) {
    public static ContaRespostaDTO de(Conta conta) {
        String tipo = conta instanceof ContaCorrente ? "corrente"
                : conta instanceof ContaPoupanca ? "poupanca" : "conta";
        Double taxaManutencao = conta instanceof ContaCorrente corrente
                ? corrente.getTaxaManutencaoMensal() : null;
        Double taxaRendimento = conta instanceof ContaPoupanca poupanca
                ? poupanca.getTaxaRendimentoAnual() : null;
        return new ContaRespostaDTO(conta.getNumeroConta(), conta.getSaldo(), tipo,
                taxaManutencao, taxaRendimento);
    }
}
