package br.com.cdb.bancoDigitalProjetoFinalCDB.config;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.ClientePasswordEncoder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.math.BigDecimal;
import java.util.Map;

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void demoProfileSeedsOnlyFictitiousCustomerAndAccount() {
        Cliente cliente = clienteRepository.findByCpf("52998224725");
        assertEquals("Cliente Demonstração", cliente.getNome());
        assertNotEquals("Demo@1234", cliente.getSenha());
        assertTrue(passwordEncoder.matches("Demo@1234", cliente.getSenha()));

        List<Conta> contas = contaRepository.findByClienteId(cliente.getId());
        assertEquals(1, contas.size());
        assertEquals(new BigDecimal("1000.00"), contas.get(0).getSaldo());
    }

    @Test
    void monetaryColumnsUseFixedScaleDecimal() {
        assertDecimalColumn("CONTA", "SALDO");
        assertDecimalColumn("CONTA_CORRENTE", "TAXA_MANUTENCAO_MENSAL");
        assertDecimalColumn("CONTA_POUPANCA", "TAXA_RENDIMENTO_ANUAL", 6);
        assertDecimalColumn("CARTAO", "FATURA_ATUAL");
        assertDecimalColumn("CARTAO_CREDITO", "LIMITE_CREDITO");
        assertDecimalColumn("CARTAO_CREDITO", "GASTOS_MENSAIS");
        assertDecimalColumn("CARTAO_CREDITO", "TAXA_UTILIZACAO");
        assertDecimalColumn("CARTAO_DEBITO", "LIMITE_DIARIO");
        assertDecimalColumn("CARTAO_DEBITO", "VALOR_GASTO_HOJE");
        assertDecimalColumn("SEGURO", "VALOR");
        assertDecimalColumn("TRANSFERENCIAS", "VALOR");
    }

    private void assertDecimalColumn(String table, String column) {
        assertDecimalColumn(table, column, 2);
    }

    private void assertDecimalColumn(String table, String column, int scale) {
        List<Map<String, Object>> columns = jdbcTemplate.queryForList("""
                SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, NUMERIC_SCALE
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = 'PUBLIC' AND UPPER(COLUMN_NAME) = ?
                """, column);
        Map<String, Object> match = columns.stream()
                .filter(item -> item.get("TABLE_NAME").toString().equalsIgnoreCase(table))
                .findFirst()
                .orElseThrow(() -> new AssertionError(table + "." + column + " não encontrado: " + columns));
        assertTrue(List.of("DECIMAL", "NUMERIC").contains(match.get("DATA_TYPE").toString().toUpperCase()),
                table + "." + column + " deve ser um tipo decimal");
        assertEquals(scale, ((Number) match.get("NUMERIC_SCALE")).intValue(),
                table + "." + column + " deve ter escala " + scale);
    }
}
