package br.com.cdb.bancoDigitalProjetoFinalCDB.config;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.ClientePasswordEncoder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("demo")
class DemoProfileDataTest {
    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private ClientePasswordEncoder passwordEncoder;

    @Test
    void demoProfileSeedsOnlyFictitiousCustomerAndAccount() {
        Cliente cliente = clienteRepository.findByCpf("52998224725");
        assertEquals("Cliente Demonstração", cliente.getNome());
        assertNotEquals("Demo@1234", cliente.getSenha());
        assertTrue(passwordEncoder.matches("Demo@1234", cliente.getSenha()));

        List<Conta> contas = contaRepository.findByClienteId(cliente.getId());
        assertEquals(1, contas.size());
        assertEquals(1000.0, contas.get(0).getSaldo());
    }
}
