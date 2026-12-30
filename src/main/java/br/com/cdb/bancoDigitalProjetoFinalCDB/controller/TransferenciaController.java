package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.TransferenciaRespostaDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.TransferenciaRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Transferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.AutorizacaoTitularService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.service.TransferenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/transferencias")
public class TransferenciaController {

    @Autowired
    private TransferenciaService transferenciaService;

    @Autowired
    private AutorizacaoTitularService autorizacao;

    @PostMapping
    public ResponseEntity<TransferenciaRespostaDTO> realizarPix(
            @Valid @ModelAttribute TransferenciaRequestDTO request,
            @AuthenticationPrincipal UserDetails usuario) {

        autorizacao.exigirConta(request.origemId(), usuario.getUsername());
        Transferencia t = transferenciaService.realizarTransferenciaPix(request.origemId(), request.destinoId(),
                request.valor(), request.descricao());
        return ResponseEntity.ok(TransferenciaRespostaDTO.de(t));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferenciaRespostaDTO> buscarPorId(@PathVariable Long id,
                                                                 @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirTransferencia(id, usuario.getUsername());
        return ResponseEntity.ok(TransferenciaRespostaDTO.de(transferenciaService.buscarTransferenciaPorId(id)));
    }

    @GetMapping("/conta/{contaId}")
    public ResponseEntity<List<TransferenciaRespostaDTO>> listarPorConta(@PathVariable Long contaId,
                                                                         @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirConta(contaId, usuario.getUsername());
        return ResponseEntity.ok(transferenciaService.listarTransferenciasPorConta(contaId).stream()
                .map(TransferenciaRespostaDTO::de).collect(Collectors.toList()));
    }
}
