package br.com.cdb.bancoDigitalProjetoFinalCDB.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "contaPoupanca")
@PrimaryKeyJoinColumn(name = "numero_conta")
public class ContaPoupanca extends Conta{
    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal taxaRendimentoAnual = BigDecimal.ZERO.setScale(6);

    public BigDecimal getTaxaRendimentoAnual() {
        return taxaRendimentoAnual;
    }

    public void setTaxaRendimentoAnual(BigDecimal taxaRendimentoAnual) {
        this.taxaRendimentoAnual = taxaRendimentoAnual;
    }

    public ContaPoupanca() {
    }
    
    public ContaPoupanca(long numeroConta, BigDecimal saldo, Cliente cliente, BigDecimal taxaRendimentoAnual) {
        super(numeroConta, saldo, cliente);
        this.taxaRendimentoAnual = taxaRendimentoAnual;
    }
}
