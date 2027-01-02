package br.com.cdb.bancoDigitalProjetoFinalCDB.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TiposSeguro;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "seguro")
public class Seguro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroApolice;

    @Enumerated(EnumType.STRING)
    private TiposSeguro tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor = BigDecimal.ZERO.setScale(2);

    private String dataInicio;

    @ManyToOne
    @JoinColumn(name = "cartao_credito_id")
    private CartaoCredito cartaoCredito;

    public Long getId() {
        return id;
    }

    public String getNumeroApolice() {
        return numeroApolice;
    }

    public void setNumeroApolice(String numeroApolice) {
        this.numeroApolice = numeroApolice;
    }

    public TiposSeguro getTipo() {
        return tipo;
    }

    public void setTipo(TiposSeguro tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(String dataInicio) {
        this.dataInicio = dataInicio;
    }

    public CartaoCredito getCartaoCredito() {
        return cartaoCredito;
    }

    public void setCartaoCredito(CartaoCredito cartaoCredito) {
        this.cartaoCredito = cartaoCredito;
    }

    public Seguro() {
    }

    public Seguro(Long id, String numeroApolice, TiposSeguro tipo, BigDecimal valor, String dataInicio, CartaoCredito cartaoCredito) {
        this.id = id;
        this.numeroApolice = numeroApolice;
        this.tipo = tipo;
        this.valor = valor;
        this.dataInicio = dataInicio;
        this.cartaoCredito = cartaoCredito;
    }
}

