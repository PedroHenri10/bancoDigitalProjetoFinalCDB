package br.com.cdb.bancoDigitalProjetoFinalCDB.service;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoCredito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoDebito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.OperacaoNaoPermitidaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.CartaoRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("demo")
class CartaoServicePersistenceTest {
    @Autowired
    private CartaoService cartaoService;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private EntityManager entityManager;

    private Cliente cliente;
    private Conta conta;

    @BeforeEach
    void setUp() {
        cliente = clienteRepository.findByCpf("52998224725");
        conta = contaRepository.findByClienteId(cliente.getId()).get(0);
        conta.setSaldo(new BigDecimal("1000.00"));
        contaRepository.saveAndFlush(conta);
        entityManager.clear();
    }

    @Test
    void invoicePaymentPersistsTheAccountAndCardBalances() {
        CartaoCredito cartao = new CartaoCredito();
        cartao.setTipo(TipoCartao.CREDITO);
        cartao.setStatus(StatusCartao.ATIVO);
        cartao.setSenha(1234);
        cartao.setCliente(cliente);
        cartao.setConta(conta);
        cartao.setFaturaAtual(new BigDecimal("125.50"));
        cartao.setLimiteCredito(new BigDecimal("1000.00"));
        cartao.setGastosMensais(new BigDecimal("125.50"));
        cartao.setTaxaUtilizacao(BigDecimal.ZERO.setScale(2));
        cartao = cartaoRepository.saveAndFlush(cartao);

        cartaoService.realizarPagamentoFatura(cartao.getNumeroCartao());
        entityManager.clear();

        Conta contaRecarregada = contaRepository.findById(conta.getNumeroConta()).orElseThrow();
        CartaoCredito cartaoRecarregado = (CartaoCredito) cartaoRepository.findById(cartao.getNumeroCartao()).orElseThrow();
        assertEquals(new BigDecimal("874.50"), contaRecarregada.getSaldo());
        assertEquals(new BigDecimal("0.00"), cartaoRecarregado.getFaturaAtual());
        assertEquals(new BigDecimal("0.00"), cartaoRecarregado.getGastosMensais());
    }

    @Test
    void debitPaymentPersistsTheAccountAndDailySpendAndRejectsInactiveCards() {
        CartaoDebito cartao = new CartaoDebito();
        cartao.setTipo(TipoCartao.DEBITO);
        cartao.setStatus(StatusCartao.ATIVO);
        cartao.setSenha(1234);
        cartao.setCliente(cliente);
        cartao.setConta(conta);
        cartao.setLimiteDiario(new BigDecimal("250.00"));
        cartao = cartaoRepository.saveAndFlush(cartao);

        cartaoService.realizarPagamentoDebito(cartao.getNumeroCartao(), new BigDecimal("49.25"));
        entityManager.clear();

        Conta contaRecarregada = contaRepository.findById(conta.getNumeroConta()).orElseThrow();
        CartaoDebito cartaoRecarregado = (CartaoDebito) cartaoRepository.findById(cartao.getNumeroCartao()).orElseThrow();
        assertEquals(new BigDecimal("950.75"), contaRecarregada.getSaldo());
        assertEquals(new BigDecimal("49.25"), cartaoRecarregado.getValorGastoHoje());

        cartaoRecarregado.setStatus(StatusCartao.INATIVO);
        cartaoRepository.saveAndFlush(cartaoRecarregado);
        assertThrows(OperacaoNaoPermitidaException.class,
                () -> cartaoService.realizarPagamentoDebito(cartaoRecarregado.getNumeroCartao(), BigDecimal.ONE));
        entityManager.clear();
        assertEquals(new BigDecimal("950.75"),
                contaRepository.findById(conta.getNumeroConta()).orElseThrow().getSaldo());
    }
}
