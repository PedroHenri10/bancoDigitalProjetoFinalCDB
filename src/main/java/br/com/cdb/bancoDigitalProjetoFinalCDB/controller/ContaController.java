package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.ContaCriacaoDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.ContaRespostaDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaCorrente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.ContaPoupanca;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.AutorizacaoTitularService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.service.ContaService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.ValorOperacaoRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/contas")
public class ContaController {

    @Autowired
    private ContaService contaService;

    @Autowired
    private AutorizacaoTitularService autorizacao;

    @PostMapping("/corrente")
    public ResponseEntity<ContaRespostaDTO> criarContaCorrente(@Valid @RequestBody ContaCriacaoDTO request,
                                                                @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCliente(request.clienteId(), usuario.getUsername());
        ContaCorrente conta = new ContaCorrente();
        conta.setCliente(clientePara(request.clienteId()));
        return ResponseEntity.ok(ContaRespostaDTO.de(contaService.criarContaCorrente(conta)));
    }

    @PostMapping("/poupanca")
    public ResponseEntity<ContaRespostaDTO> criarContaPoupanca(@Valid @RequestBody ContaCriacaoDTO request,
                                                                @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCliente(request.clienteId(), usuario.getUsername());
        ContaPoupanca conta = new ContaPoupanca();
        conta.setCliente(clientePara(request.clienteId()));
        return ResponseEntity.ok(ContaRespostaDTO.de(contaService.criarContaPoupanca(conta)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContaRespostaDTO> buscarConta(@PathVariable Long id,
                                                         @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        return ResponseEntity.ok(ContaRespostaDTO.de(contaService.buscarContaPorId(id)));
    }

    @GetMapping
    public ResponseEntity<List<ContaRespostaDTO>> listarContas(@AuthenticationPrincipal UserDetails usuario) {
        Long clienteId = autorizacao.clienteAutenticado(usuario.getUsername()).getId();
        return ResponseEntity.ok(contaService.listarContasDoCliente(clienteId).stream()
                .map(ContaRespostaDTO::de).collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerConta(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        contaService.removerConta(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/saldo")
    public ResponseEntity<BigDecimal> consultarSaldo(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        return ResponseEntity.ok(contaService.consultarSaldo(id));
    }

    @PostMapping("/{id}/deposito")
    public ResponseEntity<Void> depositar(@PathVariable Long id, @Valid @RequestBody ValorOperacaoRequestDTO request,
                                          @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        contaService.realizarDeposito(id, request.valor());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/saque")
    public ResponseEntity<Void> sacar(@PathVariable Long id, @Valid @RequestBody ValorOperacaoRequestDTO request,
                                      @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        contaService.realizarSaque(id, request.valor());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/manutencao")
    public ResponseEntity<Void> aplicarManutencao(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        contaService.aplicarTaxaManutencaoMensal(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/rendimentos")
    public ResponseEntity<Void> aplicarRendimento(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(id, usuario.getUsername());
        contaService.aplicarRendimentoMensal(id);
        return ResponseEntity.ok().build();
    }

    private Cliente clientePara(Long clienteId) {
        Cliente cliente = new Cliente();
        cliente.setId(clienteId);
        return cliente;
    }
}
