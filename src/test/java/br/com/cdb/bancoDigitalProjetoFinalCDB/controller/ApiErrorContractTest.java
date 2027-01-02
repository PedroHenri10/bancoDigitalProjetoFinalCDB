package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ApiErrorContractTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Test
    void unauthenticatedRequestsUseTheCommonErrorShape() throws Exception {
        mockMvc.perform(get("/contas"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Autenticação necessária."))
                .andExpect(jsonPath("$.path").value("/contas"));
    }

    @Test
    void invalidMoneyRequestReturnsFieldErrorsWithoutCallingTheOperation() throws Exception {
        Cliente cliente = clienteRepository.findByCpf("52998224725");
        Conta conta = contaRepository.findByClienteId(cliente.getId()).get(0);
        String authorization = Base64.getEncoder().encodeToString(
                "52998224725:Demo@1234".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(post("/contas/{id}/deposito", conta.getNumeroConta())
                        .header("Authorization", "Basic " + authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/contas/" + conta.getNumeroConta() + "/deposito"))
                .andExpect(jsonPath("$.fields.valor").exists());
    }
}
