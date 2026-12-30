package br.com.cdb.bancoDigitalProjetoFinalCDB.security;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.CartaoRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.SeguroRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.TransferenciaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AutorizacaoTitularServiceTest {
    private ContaRepository contaRepository;
    private AutorizacaoTitularService autorizacao;

    @BeforeEach
    void setUp() {
        ClienteRepository clienteRepository = mock(ClienteRepository.class);
        contaRepository = mock(ContaRepository.class);
        autorizacao = new AutorizacaoTitularService(clienteRepository, contaRepository,
                mock(CartaoRepository.class), mock(TransferenciaRepository.class), mock(SeguroRepository.class));
    }

    @Test
    void onlyTheAccountHolderCanAccessAnAccount() {
        Cliente cliente = new Cliente();
        cliente.setCpf("12345678909");
        Conta conta = new Conta();
        conta.setCliente(cliente);
        when(contaRepository.findById(7L)).thenReturn(Optional.of(conta));

        assertDoesNotThrow(() -> autorizacao.exigirConta(7L, "12345678909"));
        assertThrows(AccessDeniedException.class, () -> autorizacao.exigirConta(7L, "98765432100"));
    }
}
