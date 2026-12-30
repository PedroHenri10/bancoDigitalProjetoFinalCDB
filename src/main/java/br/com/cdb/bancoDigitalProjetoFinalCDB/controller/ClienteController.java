package br.com.cdb.bancoDigitalProjetoFinalCDB.controller;

import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.ClienteRequestDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.dto.ClienteRespostaDTO;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.security.AutorizacaoTitularService;
import br.com.cdb.bancoDigitalProjetoFinalCDB.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

	@Autowired
	private ClienteService clienteService;

    @Autowired
    private AutorizacaoTitularService autorizacao;
	
	@PostMapping
	public ResponseEntity<ClienteRespostaDTO> criarCliente(@Valid @RequestBody ClienteRequestDTO request){
		Cliente cliente = new Cliente();
		copiarDados(request, cliente);
		return ResponseEntity.ok(ClienteRespostaDTO.de(clienteService.criarCliente(cliente)));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ClienteRespostaDTO> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCliente(id, usuario.getUsername());
		return ResponseEntity.ok(ClienteRespostaDTO.de(clienteService.buscarClientePorId(id)));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<ClienteRespostaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequestDTO request,
                                                         @AuthenticationPrincipal UserDetails usuario){
        autorizacao.exigirCliente(id, usuario.getUsername());
        Cliente cliente = new Cliente();
        copiarDados(request, cliente);
		return ResponseEntity.ok(ClienteRespostaDTO.de(clienteService.atualizarCliente(id, cliente)));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> remover(@PathVariable Long id, @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCliente(id, usuario.getUsername());
        clienteService.removerCliente(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ClienteRespostaDTO>> listarTodos(@AuthenticationPrincipal UserDetails usuario) {
        return ResponseEntity.ok(List.of(ClienteRespostaDTO.de(autorizacao.clienteAutenticado(usuario.getUsername()))));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ClienteRespostaDTO>> buscarPorNome(@RequestParam String nome,
                                                                   @AuthenticationPrincipal UserDetails usuario) {
        Cliente cliente = autorizacao.clienteAutenticado(usuario.getUsername());
        if (!cliente.getNome().toLowerCase(Locale.ROOT).contains(nome.toLowerCase(Locale.ROOT))) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(List.of(ClienteRespostaDTO.de(cliente)));
    }

    @GetMapping("/info/{id}")
    public ResponseEntity<ClienteRespostaDTO> informacoes(@PathVariable Long id,
                                                           @AuthenticationPrincipal UserDetails usuario) {
        autorizacao.exigirCliente(id, usuario.getUsername());
        return ResponseEntity.ok(ClienteRespostaDTO.de(clienteService.buscarClientePorId(id)));
    }

    private void copiarDados(ClienteRequestDTO request, Cliente cliente) {
        cliente.setNome(request.nome());
        cliente.setCpf(request.cpf());
        cliente.setDataNasc(request.dataNasc());
        cliente.setRua(request.rua());
        cliente.setNumero(request.numero());
        cliente.setEstado(request.estado());
        cliente.setCidade(request.cidade());
        cliente.setCep(request.cep());
        cliente.setSenha(request.senha());
    }
}

