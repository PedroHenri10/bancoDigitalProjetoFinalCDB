package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.SeguroRespostaDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Seguro;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.AutorizacaoTitularService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.service.SeguroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/seguros")
public class SeguroController {

    @Autowired
    private SeguroService seguroService;

    @Autowired
    private AutorizacaoTitularService autorizacao;

    @PostMapping("/contratar/viagem/{cartaoId}")
    public ResponseEntity<SeguroRespostaDTO> contratarSeguroViagem(@PathVariable Long cartaoId,
                                                                    @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCartao(cartaoId, usuario.getUsername());
        Seguro seguro = seguroService.contratarSeguroViagem(cartaoId);
        return ResponseEntity.ok(seguroService.converterParaDTO(seguro));
    }

    @DeleteMapping("/{id}/cancelar")
    public ResponseEntity<SeguroRespostaDTO> cancelarSeguro(@PathVariable Long id,
                                                              @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirSeguro(id, usuario.getUsername());
        Seguro seguro = seguroService.cancelarSeguro(id);
        return ResponseEntity.ok(seguroService.converterParaDTO(seguro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SeguroRespostaDTO> buscarSeguroPorId(@PathVariable Long id,
                                                                @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirSeguro(id, usuario.getUsername());
        Seguro seguro = seguroService.buscarSeguroPorId(id);
        return ResponseEntity.ok(seguroService.converterParaDTO(seguro));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<SeguroRespostaDTO>> listarSegurosPorCliente(@PathVariable Long clienteId,
                                                                            @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCliente(clienteId, usuario.getUsername());
        return ResponseEntity.ok(seguroService.listarSegurosPorCliente(clienteId));
    }
}