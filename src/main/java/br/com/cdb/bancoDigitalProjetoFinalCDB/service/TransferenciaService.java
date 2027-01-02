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
import br.com.cdb.bancoDigitalProjetoFinalCDB.util.Money;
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
        if (contaOrigemId == null || contaDestinoId == null) {
            throw new TransferenciaInvalidaException("As contas de origem e destino são obrigatórias.");
        }
        if (Objects.equals(contaOrigemId, contaDestinoId)) {
            throw new TransferenciaInvalidaException("As contas de origem e destino devem ser diferentes.");
        }
        BigDecimal valorTransferencia = Money.positive(valor, "Valor da transferência");

        Long primeiroId = Math.min(contaOrigemId, contaDestinoId);
        Long segundoId = Math.max(contaOrigemId, contaDestinoId);
        Conta primeiraConta = contaRepository.findByIdForUpdate(primeiroId)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta da transferência não encontrada."));
        Conta segundaConta = contaRepository.findByIdForUpdate(segundoId)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta da transferência não encontrada."));
        Conta origem = primeiraConta.getNumeroConta() == contaOrigemId ? primeiraConta : segundaConta;
        Conta destino = primeiraConta.getNumeroConta() == contaDestinoId ? primeiraConta : segundaConta;

        BigDecimal novoSaldoDestino = Money.normalize(destino.getSaldo().add(valorTransferencia), "Saldo de destino");
        BigDecimal novoSaldoOrigem = Money.normalize(origem.getSaldo().subtract(valorTransferencia), "Saldo de origem");
        if (origem.getSaldo().compareTo(valorTransferencia) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente na conta de origem.");
        }

        origem.setSaldo(novoSaldoOrigem);
        destino.setSaldo(novoSaldoDestino);

        contaRepository.save(origem);
        contaRepository.save(destino);

        Transferencia transferencia = new Transferencia(valorTransferencia, descricao, TipoTransferencia.PIX, origem, destino);
        transferencia.setStatus(StatusTransferencia.CONCLUIDA);
        return transferenciaRepository.save(transferencia);
    }

    public List<Transferencia> listarTransferenciasPorConta(Long contaId) {
        return transferenciaRepository.findByContaOrigem_NumeroContaOrContaDestino_NumeroConta(contaId, contaId);
    }

    public Transferencia buscarTransferenciaPorId(Long id) {
        return transferenciaRepository.findById(id)
                .orElseThrow(() -> new br.com.cdb.bancoDigitalProjetoFinalCDB.exception.TransferenciaNaoEncontradaException(
                        "Transferência não encontrada."));
    }
}
