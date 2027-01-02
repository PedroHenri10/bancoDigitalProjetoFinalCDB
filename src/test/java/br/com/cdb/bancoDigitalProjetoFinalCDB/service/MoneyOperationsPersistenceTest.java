package br.com.cdb.bancoDigitalProjetoFinalCDB.service;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaCorrente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Transferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.DadosInvalidosException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SaldoInsuficienteException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.TransferenciaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("demo")
class MoneyOperationsPersistenceTest {
    @Autowired
    private ContaService contaService;

    @Autowired
    private TransferenciaService transferenciaService;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private TransferenciaRepository transferenciaRepository;

    @Autowired
    private EntityManager entityManager;

    private Conta origem;
    private Conta destino;

    @BeforeEach
    void setUp() {
        Cliente cliente = clienteRepository.findByCpf("52998224725");
        origem = contaRepository.findByClienteId(cliente.getId()).get(0);
        origem.setSaldo(new BigDecimal("1000.00"));
        contaRepository.saveAndFlush(origem);

        ContaCorrente novaConta = new ContaCorrente();
        novaConta.setCliente(cliente);
        novaConta.setSaldo(new BigDecimal("0.00"));
        destino = contaRepository.saveAndFlush(novaConta);
        entityManager.clear();
    }

    @Test
    void depositsAndWithdrawalsPersistExactDecimalBalances() {
        contaService.realizarDeposito(origem.getNumeroConta(), new BigDecimal("30.25"));
        contaService.realizarSaque(origem.getNumeroConta(), new BigDecimal("10.10"));
        entityManager.clear();

        assertEquals(new BigDecimal("1020.15"),
                contaRepository.findById(origem.getNumeroConta()).orElseThrow().getSaldo());
    }

    @Test
    void transferPersistsBothAccountsAndHistory() {
        Transferencia transferencia = transferenciaService.realizarTransferenciaPix(
                origem.getNumeroConta(), destino.getNumeroConta(), new BigDecimal("250.50"), "teste");
        entityManager.clear();

        assertEquals(new BigDecimal("749.50"),
                contaRepository.findById(origem.getNumeroConta()).orElseThrow().getSaldo());
        assertEquals(new BigDecimal("250.50"),
                contaRepository.findById(destino.getNumeroConta()).orElseThrow().getSaldo());
        List<Transferencia> historico = transferenciaRepository
                .findByContaOrigem_NumeroContaOrContaDestino_NumeroConta(
                        origem.getNumeroConta(), origem.getNumeroConta());
        assertEquals(1, historico.size());
        assertEquals(transferencia.getId(), historico.get(0).getId());
    }

    @Test
    void rejectsZeroAndNegativeDepositsAndWithdrawals() {
        assertThrows(DadosInvalidosException.class,
                () -> contaService.realizarDeposito(origem.getNumeroConta(), BigDecimal.ZERO));
        assertThrows(DadosInvalidosException.class,
                () -> contaService.realizarSaque(origem.getNumeroConta(), new BigDecimal("-1.00")));
        entityManager.clear();

        assertEquals(new BigDecimal("1000.00"),
                contaRepository.findById(origem.getNumeroConta()).orElseThrow().getSaldo());
    }

    @Test
    void failedTransfersLeaveBalancesAndHistoryUnchanged() {
        int historicoAntes = transferenciaRepository
                .findByContaOrigem_NumeroContaOrContaDestino_NumeroConta(
                        origem.getNumeroConta(), origem.getNumeroConta()).size();

        assertThrows(SaldoInsuficienteException.class,
                () -> transferenciaService.realizarTransferenciaPix(
                        origem.getNumeroConta(), destino.getNumeroConta(),
                        new BigDecimal("1000.01"), "saldo insuficiente"));
        assertThrows(DadosInvalidosException.class,
                () -> transferenciaService.realizarTransferenciaPix(
                        origem.getNumeroConta(), destino.getNumeroConta(),
                        new BigDecimal("-1.00"), "valor negativo"));
        entityManager.clear();

        assertEquals(new BigDecimal("1000.00"),
                contaRepository.findById(origem.getNumeroConta()).orElseThrow().getSaldo());
        assertEquals(new BigDecimal("0.00"),
                contaRepository.findById(destino.getNumeroConta()).orElseThrow().getSaldo());
        assertEquals(historicoAntes, transferenciaRepository
                .findByContaOrigem_NumeroContaOrContaDestino_NumeroConta(
                        origem.getNumeroConta(), origem.getNumeroConta()).size());
    }
}
