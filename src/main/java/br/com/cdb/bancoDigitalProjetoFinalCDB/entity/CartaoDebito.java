package br.com.cdb.bancoDigitalProjetoFinalCDB.entity;

import com.fasterxml.jackson.annotation.JsonTypeName;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.math.BigDecimal;

@JsonTypeName("debito")
@Entity
@Table(name = "cartaoDebito")
@PrimaryKeyJoinColumn(name = "numero_cartao")
public class CartaoDebito extends Cartao{
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal limiteDiario = BigDecimal.ZERO.setScale(2);
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valorGastoHoje = BigDecimal.ZERO.setScale(2);
    private LocalDate dataUltimoGasto;

    public CartaoDebito() {
    }

    public CartaoDebito(Long numeroCartao, int senha, StatusCartao status, TipoCartao tipo, Conta conta, Cliente cliente, BigDecimal faturaAtual, BigDecimal limiteDiario, BigDecimal valorGastoHoje, LocalDate dataUltimoGasto) {
        super(numeroCartao, senha, status, tipo, conta, cliente, faturaAtual);
        this.limiteDiario = limiteDiario;
        this.valorGastoHoje = valorGastoHoje;
        this.dataUltimoGasto = dataUltimoGasto;
    }

    public BigDecimal getLimiteDiario() {
        return limiteDiario;
    }

    public void setLimiteDiario(BigDecimal limiteDiario) {
        this.limiteDiario = limiteDiario;
    }

    public BigDecimal getValorGastoHoje(){ return valorGastoHoje; }

    public void setValorGastoHoje(BigDecimal valorGastoHoje){ this.valorGastoHoje = valorGastoHoje; }

    public LocalDate getDataUltimoGasto(){ return dataUltimoGasto; }

    public void setDataUltimoGasto(LocalDate dataUltimoGasto){ this.dataUltimoGasto = dataUltimoGasto; }
}
