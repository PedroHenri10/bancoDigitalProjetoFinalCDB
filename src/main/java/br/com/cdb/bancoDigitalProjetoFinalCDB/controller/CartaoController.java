package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.CartaoRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.CartaoRespostaDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.CartaoSenhaRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.LimiteCreditoRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.LimiteDiarioRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.ValorOperacaoRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.AutorizacaoTitularService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoCredito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.service.CartaoService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoDebito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.ContaNaoEncontradaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/cartoes")
public class CartaoController {

    @Autowired
    private CartaoService cartaoService;
    
    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private AutorizacaoTitularService autorizacao;

    @PostMapping("/credito")
    public ResponseEntity<CartaoRespostaDTO> criarCartaoCredito(@Valid @RequestBody CartaoRequestDTO request,
                                                                  @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirConta(request.contaId(), usuario.getUsername());
        CartaoCredito cartao = new CartaoCredito();
        cartao.setSenha(request.senha());
        cartao.setConta(contaPara(request.contaId()));
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.criarCartaoCredito(cartao)));
    }

    @PostMapping("/credito/{id}/gasto")
    public ResponseEntity<CartaoRespostaDTO> adicionarGasto(@PathVariable Long id, @Valid @RequestBody ValorOperacaoRequestDTO request,
                                                             @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.adicionarGasto(id, request.valor())));
    }

    @GetMapping("/credito/{id}/fatura")
    public ResponseEntity<String> consultarFatura(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(cartaoService.consultarFatura(id));
    }

    @PostMapping("/credito/{id}/pagar")
    public ResponseEntity<CartaoRespostaDTO> pagarFatura(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.realizarPagamentoFatura(id)));
    }

    @PostMapping("/credito/{id}/fechar")
    public ResponseEntity<CartaoRespostaDTO> fecharFatura(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.fecharFaturaComTaxa(id)));
    }

    @PutMapping("/credito/{id}/limite")
    public ResponseEntity<CartaoRespostaDTO> ajustarLimiteCredito(@PathVariable Long id, @Valid @RequestBody LimiteCreditoRequestDTO request,
                                                                  @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.ajustarLimiteCredito(id, request.limite())));
    }

    @PostMapping("/debito")
    public ResponseEntity<CartaoRespostaDTO> criarCartaoDebito(@Valid @RequestBody CartaoRequestDTO request,
                                                                @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirConta(request.contaId(), usuario.getUsername());
        CartaoDebito cartao = new CartaoDebito();
        cartao.setSenha(request.senha());
        cartao.setConta(contaPara(request.contaId()));
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.criarCartaoDebito(cartao)));
    }


    @PostMapping("/debito/{id}/pagar")
    public ResponseEntity<CartaoRespostaDTO> realizarPagamentoDebito(@PathVariable Long id, @Valid @RequestBody ValorOperacaoRequestDTO request,
                                                                     @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.realizarPagamentoDebito(id, request.valor())));
    }

    @PutMapping("/debito/{id}/limite-diario")
    public ResponseEntity<CartaoRespostaDTO> ajustarLimiteDiario(@PathVariable Long id, @Valid @RequestBody LimiteDiarioRequestDTO request,
                                                                  @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.ajustarLimiteDiario(id, request.novoLimite())));
    }

    @PutMapping("/{id}/senha")
    public ResponseEntity<CartaoRespostaDTO> alterarSenha(@PathVariable Long id, @Valid @RequestBody CartaoSenhaRequestDTO request,
                                                           @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.alterarSenha(id, request.novaSenha())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartaoRespostaDTO> buscarPorId(@PathVariable Long id,
                                                          @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.buscarCartaoPorId(id)));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<CartaoRespostaDTO>> listarPorCliente(@PathVariable Long clienteId,
                                                                     @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCliente(clienteId, usuario.getUsername());
        return ResponseEntity.ok(cartaoService.listarCartoesPorCliente(clienteId).stream()
                .map(CartaoRespostaDTO::de).collect(Collectors.toList()));
    }
    @GetMapping("/conta/{numeroConta}")
    public ResponseEntity<List<CartaoRespostaDTO>> listarPorConta(@PathVariable long numeroConta,
                                                                   @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(numeroConta, usuario.getUsername());
        return ResponseEntity.ok(cartaoService.listarCartoesPorConta(contaPara(numeroConta)).stream()
                .map(CartaoRespostaDTO::de).collect(Collectors.toList()));
    }

    @PutMapping("/{id}/ativar")
    public ResponseEntity<CartaoRespostaDTO> ativar(@PathVariable Long id,
                                                     @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.ativarCartao(id)));
    }

    @PutMapping("/{id}/desativar")
    public ResponseEntity<CartaoRespostaDTO> desativar(@PathVariable Long id,
                                                        @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCartao(id, usuario.getUsername());
        return ResponseEntity.ok(CartaoRespostaDTO.de(cartaoService.desativarCartao(id)));
    }

    private Conta contaPara(long numeroConta) {
        return contaRepository.findByNumeroConta(numeroConta)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta não encontrada."));
    }

}
