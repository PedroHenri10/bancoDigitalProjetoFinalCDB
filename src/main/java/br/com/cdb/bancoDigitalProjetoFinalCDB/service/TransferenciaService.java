package br.com.cdb.bancoDigitalProjetoFinalCDB.service;

import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Transferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusTransferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoTransferencia;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.ContaNaoEncontradaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SaldoInsuficienteException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.TransferenciaInvalidaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.TransferenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class TransferenciaService {

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private TransferenciaRepository transferenciaRepository;

    @Transactional
    public Transferencia realizarTransferenciaPix(Long contaOrigemId, Long contaDestinoId, BigDecimal valor, String descricao) {
        if (contaOrigemId == null || contaDestinoId == null
                || valor == null || valor.signum() <= 0 || !Double.isFinite(valor.doubleValue())
                || valor.doubleValue() <= 0) {
            throw new TransferenciaInvalidaException("O valor da transferência deve ser positivo e válido.");
        }
        if (Objects.equals(contaOrigemId, contaDestinoId)) {
            throw new TransferenciaInvalidaException("As contas de origem e destino devem ser diferentes.");
        }

        Long primeiroId = Math.min(contaOrigemId, contaDestinoId);
        Long segundoId = Math.max(contaOrigemId, contaDestinoId);
        Conta primeiraConta = contaRepository.findByIdForUpdate(primeiroId)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta da transferência não encontrada."));
        Conta segundaConta = contaRepository.findByIdForUpdate(segundoId)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta da transferência não encontrada."));
        Conta origem = primeiraConta.getNumeroConta() == contaOrigemId ? primeiraConta : segundaConta;
        Conta destino = primeiraConta.getNumeroConta() == contaDestinoId ? primeiraConta : segundaConta;

        double valorTransferencia = valor.doubleValue();
        double novoSaldoDestino = destino.getSaldo() + valorTransferencia;
        if (!Double.isFinite(novoSaldoDestino)) {
            throw new TransferenciaInvalidaException("O valor excede o saldo máximo permitido.");
        }
        if (origem.getSaldo() < valorTransferencia) {
            throw new SaldoInsuficienteException("Saldo insuficiente na conta de origem.");
        }

        origem.setSaldo(origem.getSaldo() - valorTransferencia);
        destino.setSaldo(novoSaldoDestino);

        contaRepository.save(origem);
        contaRepository.save(destino);

        Transferencia transferencia = new Transferencia(valor, descricao, TipoTransferencia.PIX, origem, destino);
        transferencia.setStatus(StatusTransferencia.CONCLUIDA);
        return transferenciaRepository.save(transferencia);
    }

    public List<Transferencia> listarTransferenciasPorConta(Long contaId) {
        return transferenciaRepository.findByContaOrigem_NumeroContaOrContaDestino_NumeroConta(contaId, contaId);
    }

    public Transferencia buscarTransferenciaPorId(Long id) {
        return transferenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transferência não encontrada."));
    }
}
