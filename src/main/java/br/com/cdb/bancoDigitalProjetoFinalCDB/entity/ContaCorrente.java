package br.com.cdb.bancoDigitalProjetoFinalCDB.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "contaCorrente")
@PrimaryKeyJoinColumn(name = "numero_conta")
public class ContaCorrente extends Conta{

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal taxaManutencaoMensal = BigDecimal.ZERO.setScale(2);

    public BigDecimal getTaxaManutencaoMensal() {
        return taxaManutencaoMensal;
    }

    public void setTaxaManutencaoMensal(BigDecimal taxaManutencaoMensal) {
        this.taxaManutencaoMensal = taxaManutencaoMensal;
    }
    
    public ContaCorrente() {
    }

    public ContaCorrente(long numeroConta, BigDecimal saldo, Cliente cliente, BigDecimal taxaManutencaoMensal) {
        super(numeroConta, saldo, cliente);
        this.taxaManutencaoMensal = taxaManutencaoMensal;
    }
}
