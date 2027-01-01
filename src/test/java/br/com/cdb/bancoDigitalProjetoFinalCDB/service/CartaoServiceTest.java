package br.com.cdb.bancoDigitalProjetoFinalCDB.service;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoCredito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoDebito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.OperacaoNaoPermitidaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SaldoInsuficienteException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.CartaoRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.SeguroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class CartaoServiceTest {
    @Mock
    private CartaoRepository cartaoRepository;

    @Mock
    private ContaRepository contaRepository;

    @Mock
    private SeguroRepository seguroRepository;

    @Mock
    private ContaService contaService;

    @InjectMocks
    private CartaoService cartaoService;

    @Test
    void invoicePaymentDebitsTheAccountAndClearsTheCardInvoice() {
        Cliente cliente = new Cliente();
        Conta conta = new Conta(20L, new BigDecimal("500.00"), cliente);
        CartaoCredito cartao = credito(30L, conta, "125.50");
        when(cartaoRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(cartao));
        when(contaRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(conta));
        when(cartaoRepository.save(cartao)).thenReturn(cartao);

        cartaoService.realizarPagamentoFatura(30L);

        assertEquals(new BigDecimal("374.50"), conta.getSaldo());
        assertEquals(new BigDecimal("0.00"), cartao.getFaturaAtual());
        assertEquals(new BigDecimal("0.00"), cartao.getGastosMensais());
        verify(contaRepository).save(conta);
        verify(cartaoRepository).save(cartao);
        verify(contaService).atualizarCategoriaCliente(cliente);
    }

    @Test
    void invoicePaymentWithInsufficientBalanceDoesNotPersistEitherEntity() {
        Conta conta = new Conta(20L, new BigDecimal("100.00"), new Cliente());
        CartaoCredito cartao = credito(30L, conta, "125.50");
        when(cartaoRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(cartao));
        when(contaRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(conta));

        assertThrows(SaldoInsuficienteException.class, () -> cartaoService.realizarPagamentoFatura(30L));

        verify(contaRepository, never()).save(any(Conta.class));
        verify(cartaoRepository, never()).save(any(CartaoCredito.class));
        verifyNoInteractions(contaService);
    }

    @Test
    void debitPaymentRejectsInactiveCardsBeforeAccessingTheAccount() {
        CartaoDebito cartao = new CartaoDebito();
        cartao.setNumeroCartao(30L);
        cartao.setTipo(TipoCartao.DEBITO);
        cartao.setStatus(StatusCartao.INATIVO);
        when(cartaoRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(cartao));

        assertThrows(OperacaoNaoPermitidaException.class,
                () -> cartaoService.realizarPagamentoDebito(30L, BigDecimal.ONE));

        verify(cartaoRepository, never()).save(any(CartaoDebito.class));
        verifyNoInteractions(contaRepository, contaService);
    }

    private CartaoCredito credito(Long id, Conta conta, String fatura) {
        CartaoCredito cartao = new CartaoCredito();
        cartao.setNumeroCartao(id);
        cartao.setTipo(TipoCartao.CREDITO);
        cartao.setStatus(StatusCartao.ATIVO);
        cartao.setConta(conta);
        cartao.setFaturaAtual(new BigDecimal(fatura));
        cartao.setGastosMensais(new BigDecimal(fatura));
        return cartao;
    }
}
