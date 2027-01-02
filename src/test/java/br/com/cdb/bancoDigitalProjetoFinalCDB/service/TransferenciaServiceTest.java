package br.com.cdb.bancoDigitalProjetoFinalCDB.service;

import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.TransferenciaInvalidaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.DadosInvalidosException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SaldoInsuficienteException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.TransferenciaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceTest {
    @Mock
    private ContaRepository contaRepository;

    @Mock
    private TransferenciaRepository transferenciaRepository;

    @InjectMocks
    private TransferenciaService transferenciaService;

    @Test
    void rejectsInvalidAmountsBeforeLoadingOrChangingAccounts() {
        Stream.of(null, BigDecimal.ZERO, new BigDecimal("-1"), new BigDecimal("1E1000"), new BigDecimal("1E-1000"))
                .forEach(valor -> assertThrows(DadosInvalidosException.class,
                        () -> transferenciaService.realizarTransferenciaPix(1L, 2L, valor, "teste")));

        verifyNoInteractions(contaRepository, transferenciaRepository);
    }

    @Test
    void rejectsTransfersToTheSameAccount() {
        assertThrows(TransferenciaInvalidaException.class,
                () -> transferenciaService.realizarTransferenciaPix(1L, 1L, BigDecimal.ONE, "teste"));

        verifyNoInteractions(contaRepository, transferenciaRepository);
    }

    @Test
    void insufficientBalanceDoesNotSaveAccountsOrTransferHistory() {
        Conta origem = new Conta(1L, new BigDecimal("20.00"), null);
        Conta destino = new Conta(2L, new BigDecimal("5.00"), null);
        when(contaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(origem));
        when(contaRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(destino));

        assertThrows(SaldoInsuficienteException.class,
                () -> transferenciaService.realizarTransferenciaPix(
                        1L, 2L, new BigDecimal("20.01"), "saldo insuficiente"));

        verify(contaRepository, never()).save(any(Conta.class));
        verifyNoInteractions(transferenciaRepository);
    }
}
