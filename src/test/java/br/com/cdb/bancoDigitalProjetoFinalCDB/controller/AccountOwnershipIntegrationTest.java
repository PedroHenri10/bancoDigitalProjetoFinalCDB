package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaCorrente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class AccountOwnershipIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Test
    void authenticatedCustomerCannotReadAnotherCustomersAccount() throws Exception {
        Cliente outroCliente = new Cliente();
        outroCliente.setNome("Outro Cliente");
        outroCliente.setCpf("11111111111");
        outroCliente.setTipoCliente(TipoCliente.COMUM);
        outroCliente.setDataNasc(LocalDate.of(1990, 1, 1));
        outroCliente.setRua("Rua Teste");
        outroCliente.setNumero(1);
        outroCliente.setEstado("SP");
        outroCliente.setCidade("Cidade Teste");
        outroCliente.setCep("00000-001");
        outroCliente.setSenha("senha-hash-nao-usada");
        outroCliente = clienteRepository.saveAndFlush(outroCliente);

        ContaCorrente conta = new ContaCorrente();
        conta.setCliente(outroCliente);
        conta.setSaldo(new BigDecimal("100.00"));
        conta = contaRepository.saveAndFlush(conta);

        String credentials = Base64.getEncoder().encodeToString(
                "52998224725:Demo@1234".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(get("/contas/{id}/saldo", conta.getNumeroConta())
                        .header(HttpHeaders.AUTHORIZATION, "Basic " + credentials))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
