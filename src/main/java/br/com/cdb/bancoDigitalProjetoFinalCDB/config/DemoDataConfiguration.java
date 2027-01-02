package br.com.cdb.bancoDigitalProjetoFinalCDB.config;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaCorrente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.ClientePasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.math.BigDecimal;

@Configuration
@Profile("demo")
public class DemoDataConfiguration {
    @Bean
    CommandLineRunner inserirDadosFicticios(ClienteRepository clienteRepository,
                                             ContaRepository contaRepository,
                                             ClientePasswordEncoder passwordEncoder) {
        return args -> {
            if (clienteRepository.existsByCpf("52998224725")) {
                return;
            }

            Cliente cliente = new Cliente();
            cliente.setNome("Cliente Demonstração");
            cliente.setCpf("52998224725");
            cliente.setTipoCliente(TipoCliente.COMUM);
            cliente.setDataNasc(LocalDate.of(1990, 1, 1));
            cliente.setRua("Rua Fictícia");
            cliente.setNumero(123);
            cliente.setEstado("SP");
            cliente.setCidade("Cidade Exemplo");
            cliente.setCep("00000-000");
            cliente.setSenha(passwordEncoder.encode("Demo@1234"));
            cliente = clienteRepository.save(cliente);

            ContaCorrente conta = new ContaCorrente();
            conta.setCliente(cliente);
            conta.setSaldo(new BigDecimal("1000.00"));
            contaRepository.save(conta);
        };
    }
}
