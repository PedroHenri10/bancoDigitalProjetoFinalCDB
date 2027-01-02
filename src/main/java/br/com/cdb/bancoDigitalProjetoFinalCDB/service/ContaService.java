package br.com.cdb.bancoDigitalProjetoFinalCDB.service;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.*;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.DadosInvalidosException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.ClienteNaoEncontradoException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.ContaNaoEncontradaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.OperacaoNaoPermitidaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SaldoInsuficienteException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ClienteRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.util.Money;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ContaService {

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private TransferenciaService transferenciaService;

    @Transactional
    public ContaCorrente criarContaCorrente(ContaCorrente conta) {
        Cliente cliente = clienteRepository.findById(conta.getCliente().getId())
            .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado."));

        conta.setSaldo(Money.ZERO);
        conta.setCliente(cliente);

        return contaRepository.save(conta);
    }

    @Transactional
    public ContaPoupanca criarContaPoupanca(ContaPoupanca conta) {
        Cliente cliente = clienteRepository.findById(conta.getCliente().getId())
            .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado."));

        conta.setSaldo(Money.ZERO);
        conta.setCliente(cliente);

        return contaRepository.save(conta);
    }
    
    public Conta buscarContaPorId(Long id) {
        return contaRepository.findById(id)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta com ID " + id + " não encontrada."));
    }

    public List<Conta> listarTodasContas() {
        return contaRepository.findAll();
    }

    public List<Conta> listarContasDoCliente(Long clienteId) {
        return contaRepository.findByClienteId(clienteId);
    }

    public Conta obterDadosConta(Long id) {
        return buscarContaPorId(id);
    }

    @Transactional
    public void removerConta(Long id) {
        Conta conta = contaParaAtualizacao(id);
        if (conta.getSaldo().signum() != 0) {
            throw new OperacaoNaoPermitidaException("Conta possui saldo e não pode ser removida.");
        }
        contaRepository.delete(conta);
    }

    public void realizarTransferencia(Long origemId, Long destinoId, BigDecimal valor) {
        transferenciaService.realizarTransferenciaPix(origemId, destinoId, valor, "Transferência PIX");
    }

    public BigDecimal consultarSaldo(Long contaId) {
        return buscarContaPorId(contaId).getSaldo();
    }

    @Transactional
    public void realizarDeposito(Long contaId, BigDecimal valor) {
        BigDecimal valorOperacao = Money.positive(valor, "Valor do depósito");
        Conta conta = contaParaAtualizacao(contaId);
        conta.setSaldo(Money.normalize(conta.getSaldo().add(valorOperacao), "Saldo"));
        atualizarCategoriaCliente(conta.getCliente());
    }

    @Transactional
    public void realizarSaque(Long contaId, BigDecimal valor) {
        BigDecimal valorOperacao = Money.positive(valor, "Valor do saque");
        Conta conta = contaParaAtualizacao(contaId);
        if (conta.getSaldo().compareTo(valorOperacao) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para saque.");
        }
        conta.setSaldo(Money.normalize(conta.getSaldo().subtract(valorOperacao), "Saldo"));
        atualizarCategoriaCliente(conta.getCliente());
    }

    @Transactional
    public void aplicarTaxaManutencaoMensal(Long contaId) {
        Conta conta = contaParaAtualizacao(contaId);
        if (conta instanceof ContaCorrente) {
            TipoCliente tipo = conta.getCliente().getTipoCliente();

            BigDecimal taxa = switch (tipo) {
                case COMUM -> new BigDecimal("12.00");
                case SUPER -> new BigDecimal("8.00");
                case PREMIUM -> Money.ZERO;
            };

            if (conta.getSaldo().compareTo(taxa) < 0) {
                throw new SaldoInsuficienteException("Saldo insuficiente para a taxa de manutenção.");
            }
            conta.setSaldo(Money.normalize(conta.getSaldo().subtract(taxa), "Saldo"));
        }
    }

    @Transactional
    public void aplicarRendimentoMensal(Long contaId) {
        Conta conta = contaParaAtualizacao(contaId);
        if (conta instanceof ContaPoupanca) {
            TipoCliente tipo = conta.getCliente().getTipoCliente();

            BigDecimal taxaAnual = switch (tipo) {
                case COMUM -> new BigDecimal("0.005");
                case SUPER -> new BigDecimal("0.007");
                case PREMIUM -> new BigDecimal("0.009");
            };

            BigDecimal taxaMensal = BigDecimal.valueOf(
                    Math.pow(1 + taxaAnual.doubleValue(), 1.0 / 12.0) - 1);
            BigDecimal novoSaldo = conta.getSaldo().multiply(BigDecimal.ONE.add(taxaMensal));
            conta.setSaldo(Money.normalize(novoSaldo, "Saldo"));
        }
    }

    public boolean contaExiste(Long contaId) {
        return contaRepository.existsById(contaId);
    }

    public boolean clienteExiste(Long clienteId) {
        return clienteRepository.existsById(clienteId);
    }

    public void atualizarCategoriaCliente(Cliente cliente) {
        BigDecimal saldoTotal = contaRepository.findByClienteId(cliente.getId()).stream()
                .map(Conta::getSaldo)
                .reduce(Money.ZERO, BigDecimal::add);

        if (saldoTotal.compareTo(new BigDecimal("10000.00")) >= 0) {
            cliente.setTipoCliente(TipoCliente.PREMIUM);
        } else if (saldoTotal.compareTo(new BigDecimal("5000.00")) >= 0) {
            cliente.setTipoCliente(TipoCliente.SUPER);
        } else {
            cliente.setTipoCliente(TipoCliente.COMUM);
        }

        clienteRepository.save(cliente);
    }

    public boolean verificarTipoConta(Long contaId, Class<?> tipoClasse) {
        Conta conta = buscarContaPorId(contaId);
        return tipoClasse.isInstance(conta);
    }

    public boolean verificarCartoesVinculados(Long contaId) {
        Conta conta = buscarContaPorId(contaId);
        return conta.getCartoes() != null && !conta.getCartoes().isEmpty();
    }

    private Conta contaParaAtualizacao(Long contaId) {
        return contaRepository.findByIdForUpdate(contaId)
                .orElseThrow(() -> new ContaNaoEncontradaException(
                        "Conta com ID " + contaId + " não encontrada."));
    }
}
