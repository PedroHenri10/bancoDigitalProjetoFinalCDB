package br.com.cdb.bancoDigitalProjetoFinalCDB.security;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Seguro;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Transferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.ClienteNaoEncontradoException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SeguroNaoEncontradoException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.CartaoRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.SeguroRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.TransferenciaRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class AutorizacaoTitularService {
    private final ClienteRepository clienteRepository;
    private final ContaRepository contaRepository;
    private final CartaoRepository cartaoRepository;
    private final TransferenciaRepository transferenciaRepository;
    private final SeguroRepository seguroRepository;

    public AutorizacaoTitularService(ClienteRepository clienteRepository,
                                     ContaRepository contaRepository,
                                     CartaoRepository cartaoRepository,
                                     TransferenciaRepository transferenciaRepository,
                                     SeguroRepository seguroRepository) {
        this.clienteRepository = clienteRepository;
        this.contaRepository = contaRepository;
        this.cartaoRepository = cartaoRepository;
        this.transferenciaRepository = transferenciaRepository;
        this.seguroRepository = seguroRepository;
    }

    public Cliente clienteAutenticado(String cpf) {
        Cliente cliente = clienteRepository.findByCpf(cpf);
        if (cliente == null) {
            throw new ClienteNaoEncontradoException("Cliente autenticado não encontrado.");
        }
        return cliente;
    }

    public void exigirCliente(Long clienteId, String cpf) {
        if (!clienteAutenticado(cpf).getId().equals(clienteId)) {
            throw new AccessDeniedException("Acesso permitido somente ao titular do cliente.");
        }
    }

    public void exigirConta(Long contaId, String cpf) {
        exigirTitular(contaRepository.findById(contaId)
                .orElseThrow(() -> new AccessDeniedException("Conta não pertence ao titular autenticado."))
                .getCliente(), cpf);
    }

    public void exigirCartao(Long cartaoId, String cpf) {
        exigirTitular(cartaoRepository.findById(cartaoId)
                .orElseThrow(() -> new AccessDeniedException("Cartão não pertence ao titular autenticado."))
                .getCliente(), cpf);
    }

    public void exigirTransferencia(Long transferenciaId, String cpf) {
        Transferencia transferencia = transferenciaRepository.findById(transferenciaId)
                .orElseThrow(() -> new AccessDeniedException("Transferência não pertence ao titular autenticado."));
        boolean titularDaOrigem = titular(transferencia.getContaOrigem().getCliente(), cpf);
        boolean titularDoDestino = titular(transferencia.getContaDestino().getCliente(), cpf);
        if (!titularDaOrigem && !titularDoDestino) {
            throw new AccessDeniedException("Acesso permitido somente aos titulares da transferência.");
        }
    }

    public void exigirSeguro(Long seguroId, String cpf) {
        Seguro seguro = seguroRepository.findById(seguroId)
                .orElseThrow(() -> new SeguroNaoEncontradoException("Seguro com ID " + seguroId + " não encontrado."));
        exigirTitular(seguro.getCartaoCredito().getCliente(), cpf);
    }

    private void exigirTitular(Cliente titular, String cpf) {
        if (!titular(titular, cpf)) {
            throw new AccessDeniedException("Acesso permitido somente ao titular do recurso.");
        }
    }

    private boolean titular(Cliente titular, String cpf) {
        return titular != null && titular.getCpf().equals(cpf);
    }
}
