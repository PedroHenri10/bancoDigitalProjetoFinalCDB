package br.com.cdb.bancoDigitalProjetoFinalCDB.service;
 
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoCredito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.CartaoDebito;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Cliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Conta;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.Seguro;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.StatusCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCliente;
import br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TiposSeguro;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.CartaoNaoEncontradoException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.ContaNaoEncontradaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.DadosInvalidosException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.LimiteCartaoExcedidoException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.OperacaoNaoPermitidaException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.exception.SaldoInsuficienteException;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.CartaoRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.SeguroRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.repository.ContaRepository;
import br.com.cdb.bancoDigitalProjetoFinalCDB.util.Money;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
 
import static br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao.CREDITO;
import static br.com.cdb.bancoDigitalProjetoFinalCDB.entity.enums.TipoCartao.DEBITO;
 
@Service
public class CartaoService {
 
    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private ContaRepository contaRepository;
 
    @Autowired
    private SeguroRepository seguroRepository;

    @Autowired
    private ContaService contaService;

    @Transactional
    public CartaoCredito criarCartaoCredito(CartaoCredito cartaoRequest) {
        validarSenha(cartaoRequest.getSenha());

        if (cartaoRequest.getConta() == null) {
            throw new DadosInvalidosException("Conta do cartão é obrigatória.");
        }
        Long numeroConta = cartaoRequest.getConta().getNumeroConta();

        Conta contaCompleta = contaRepository.findByIdForUpdate(numeroConta)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta com número " + numeroConta + " não encontrada."));

        if (contaCompleta.getCliente() == null) {
            throw new OperacaoNaoPermitidaException("A conta " + numeroConta + " não possui um cliente associado.");
        }

        cartaoRequest.setConta(contaCompleta);
        cartaoRequest.setCliente(contaCompleta.getCliente());

        boolean existe = cartaoRepository.existsByConta_NumeroContaAndTipo(contaCompleta.getNumeroConta(), CREDITO);
        if (existe) throw new OperacaoNaoPermitidaException("Cartão de crédito já existe para esta conta.");

        cartaoRequest.setTipo(CREDITO);
        cartaoRequest.setStatus(StatusCartao.INATIVO);
        cartaoRequest.setFaturaAtual(Money.ZERO);
        cartaoRequest.setLimiteCredito(definirLimiteInicial(contaCompleta.getCliente().getTipoCliente()));

        CartaoCredito salvo = cartaoRepository.save(cartaoRequest);
        criarSeguroFraudeAutomatico(salvo);
        return salvo;
    }


    @Transactional(noRollbackFor = LimiteCartaoExcedidoException.class)
    public CartaoCredito adicionarGasto(Long id, BigDecimal valor) {
        BigDecimal valorGasto = Money.positive(valor, "Valor da compra");
        CartaoCredito cartao = cartaoCreditoParaAtualizacao(id);
 
        if (cartao.getStatus() != StatusCartao.ATIVO) {
            throw new OperacaoNaoPermitidaException("Cartão inativo.");
        }
 
        BigDecimal novoTotal = Money.normalize(cartao.getFaturaAtual().add(valorGasto), "Fatura");
 
        if (novoTotal.compareTo(cartao.getLimiteCredito()) > 0) {
            cartao.setStatus(StatusCartao.BLOQUEADO);
            cartaoRepository.save(cartao);
            throw new LimiteCartaoExcedidoException("Limite excedido. Cartão bloqueado automaticamente.");
        }
 
        cartao.setFaturaAtual(novoTotal);
        cartao.setGastosMensais(Money.normalize(cartao.getGastosMensais().add(valorGasto), "Gastos mensais"));
 
        return cartaoRepository.save(cartao);
    }
    
    public String consultarFatura(Long id) {
        CartaoCredito cartao = (CartaoCredito) buscarCartaoPorId(id);
        return "Fatura atual: R$ " + cartao.getFaturaAtual() +
               " | Limite total: R$ " + cartao.getLimiteCredito() +
               " | Saldo disponível: R$ " + cartao.getLimiteCredito().subtract(cartao.getFaturaAtual()) +
               " | Taxa de utilização: R$ " + cartao.getTaxaUtilizacao();
    }
 
    @Transactional
    public CartaoCredito realizarPagamentoFatura(Long id) {
        CartaoCredito cartao = cartaoCreditoParaAtualizacao(id);
        if (cartao.getFaturaAtual().signum() <= 0) {
            throw new DadosInvalidosException("Não há fatura pendente para pagamento.");
        }
        Conta conta = contaParaAtualizacao(cartao.getConta().getNumeroConta());
        if (conta.getSaldo().compareTo(cartao.getFaturaAtual()) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente.");
        }
        conta.setSaldo(Money.normalize(conta.getSaldo().subtract(cartao.getFaturaAtual()), "Saldo"));
        cartao.setFaturaAtual(Money.ZERO);
        cartao.setGastosMensais(Money.ZERO);
        contaRepository.save(conta);
        contaService.atualizarCategoriaCliente(conta.getCliente());
        return cartaoRepository.save(cartao);
    }
 
    @Transactional
    public CartaoCredito fecharFaturaComTaxa(Long id) {
        CartaoCredito cartao = cartaoCreditoParaAtualizacao(id);
        if (cartao.getFaturaAtual().signum() <= 0) {
            throw new DadosInvalidosException("Não há fatura pendente para fechamento.");
        }
        BigDecimal limiteTaxa = cartao.getLimiteCredito().multiply(new BigDecimal("0.8"));
        if (cartao.getFaturaAtual().compareTo(limiteTaxa) >= 0) {
            BigDecimal taxa = Money.normalize(cartao.getFaturaAtual().multiply(new BigDecimal("0.05")), "Taxa");
            cartao.setTaxaUtilizacao(taxa);
            cartao.setFaturaAtual(Money.normalize(cartao.getFaturaAtual().add(taxa), "Fatura"));
        }
        return cartaoRepository.save(cartao);
    }
    
    @Transactional
    public CartaoCredito ajustarLimiteCredito(Long id, BigDecimal novoLimite) {
        BigDecimal limite = Money.positive(novoLimite, "Limite de crédito");
        CartaoCredito cartao = cartaoCreditoParaAtualizacao(id);
        if (limite.compareTo(cartao.getFaturaAtual()) < 0) {
            throw new DadosInvalidosException("O limite não pode ficar abaixo da fatura atual.");
        }
        cartao.setLimiteCredito(limite);
        return cartaoRepository.save(cartao);
    }

    @Transactional
    public CartaoDebito criarCartaoDebito(CartaoDebito cartaoRequest) {
        validarSenha(cartaoRequest.getSenha());

        if (cartaoRequest.getConta() == null) {
            throw new DadosInvalidosException("Conta do cartão é obrigatória.");
        }
        Long numeroConta = cartaoRequest.getConta().getNumeroConta();

        Conta contaCompleta = contaRepository.findByIdForUpdate(numeroConta)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta com número " + numeroConta + " não encontrada."));

        if (contaCompleta.getCliente() == null) {
            throw new OperacaoNaoPermitidaException("A conta " + numeroConta + " não possui um cliente associado.");
        }

        boolean existe = cartaoRepository.existsByConta_NumeroContaAndTipo(contaCompleta.getNumeroConta(), DEBITO);
        if (existe) {
            throw new OperacaoNaoPermitidaException("Cartão de débito já existe para esta conta.");
        }

        cartaoRequest.setConta(contaCompleta);
        cartaoRequest.setCliente(contaCompleta.getCliente());
        cartaoRequest.setTipo(DEBITO);
        cartaoRequest.setStatus(StatusCartao.INATIVO);
        cartaoRequest.setFaturaAtual(Money.ZERO);

        TipoCliente tipoCliente = contaCompleta.getCliente().getTipoCliente();
        BigDecimal limiteDiario;
        switch (tipoCliente) {
            case COMUM:
                limiteDiario = new BigDecimal("1000.00");
                break;
            case SUPER:
                limiteDiario = new BigDecimal("5000.00");
                break;
            case PREMIUM:
                limiteDiario = new BigDecimal("10000.00");
                break;
            default:
                throw new OperacaoNaoPermitidaException("Tipo de cliente inválido.");
        }
        cartaoRequest.setLimiteDiario(limiteDiario);

        return cartaoRepository.save(cartaoRequest);
    }


    @Transactional
    public Cartao realizarPagamentoDebito(Long id, BigDecimal valor) {
        BigDecimal valorPagamento = Money.positive(valor, "Valor do pagamento");
        Cartao cartao = cartaoParaAtualizacao(id);

        if (!cartao.getTipo().equals(TipoCartao.DEBITO)) {
            throw new OperacaoNaoPermitidaException("Cartão não é do tipo débito.");
        }

        CartaoDebito cartaoDebito = (CartaoDebito) cartao;
        Conta conta = cartaoDebito.getConta();

        if (cartaoDebito.getStatus() != StatusCartao.ATIVO) {
            throw new OperacaoNaoPermitidaException("Cartão inativo.");
        }

        if (cartaoDebito.getDataUltimoGasto() == null ||
                !cartaoDebito.getDataUltimoGasto().isEqual(LocalDate.now())) {
            cartaoDebito.setValorGastoHoje(Money.ZERO);
            cartaoDebito.setDataUltimoGasto(LocalDate.now());
        }

        BigDecimal totalGastoHoje = cartaoDebito.getValorGastoHoje();
        BigDecimal novoGastoHoje = Money.normalize(totalGastoHoje.add(valorPagamento), "Gasto diário");

        if (novoGastoHoje.compareTo(cartaoDebito.getLimiteDiario()) > 0) {
            throw new OperacaoNaoPermitidaException("Valor excede o limite diário do cartão.");
        }

        conta = contaParaAtualizacao(conta.getNumeroConta());
        if (conta.getSaldo().compareTo(valorPagamento) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente.");
        }

        conta.setSaldo(Money.normalize(conta.getSaldo().subtract(valorPagamento), "Saldo"));
        cartaoDebito.setValorGastoHoje(novoGastoHoje);
        cartaoDebito.setDataUltimoGasto(LocalDate.now());

        contaRepository.save(conta);
        contaService.atualizarCategoriaCliente(conta.getCliente());
        return cartaoRepository.save(cartaoDebito);
    }


    @Transactional
    public CartaoDebito ajustarLimiteDiario(Long id, BigDecimal novoLimite) {
        BigDecimal limite = Money.positive(novoLimite, "Limite diário");
        CartaoDebito cartao = cartaoDebitoParaAtualizacao(id);
        if (limite.compareTo(cartao.getValorGastoHoje()) < 0) {
            throw new DadosInvalidosException("O limite diário não pode ficar abaixo do valor já gasto hoje.");
        }
        cartao.setLimiteDiario(limite);
        return cartaoRepository.save(cartao);
    }
 
    @Transactional
    public Cartao alterarSenha(Long id, int novaSenha) {
        validarSenha(novaSenha);
        Cartao cartao = cartaoParaAtualizacao(id);
        cartao.setSenha(novaSenha);
        return cartaoRepository.save(cartao);
    }
 
    public Cartao buscarCartaoPorId(Long id) {
        return cartaoRepository.findById(id).orElseThrow(() -> new CartaoNaoEncontradoException("Cartão não encontrado."));
    }
 
    public List<Cartao> listarCartoesPorCliente(Long clienteId) {
        return cartaoRepository.findByClienteId(clienteId);
    }
 
    public List<Cartao> listarCartoesPorConta(Conta conta) {
        return cartaoRepository.findByConta(conta);
    }
 
    public Cartao ativarCartao(Long id){
        Cartao cartao = cartaoRepository.findById(id).orElseThrow(() -> new CartaoNaoEncontradoException("Cartao não encontrado."));
        cartao.setStatus(StatusCartao.ATIVO);
        return cartaoRepository.save(cartao);
    }
 
    public Cartao desativarCartao(Long id){
        Cartao cartao = cartaoRepository.findById(id).orElseThrow(() -> new CartaoNaoEncontradoException("Cartao não encontrado."));
        cartao.setStatus(StatusCartao.INATIVO);
        return cartaoRepository.save(cartao);
    }
 
    private void validarSenha(int senha){
        if(senha < 1000  || senha > 9999){
            throw new OperacaoNaoPermitidaException("Senha inválida: mínimo 4 digitos");
        }
    }
 
    private BigDecimal definirLimiteInicial(TipoCliente tipoCliente) {
        if (tipoCliente == null) {
            throw new OperacaoNaoPermitidaException("Tipo de cliente não informado.");
        }
 
        switch (tipoCliente) {
            case COMUM:
                return new BigDecimal("1000.00");
            case SUPER:
                return new BigDecimal("5000.00");
            case PREMIUM:
                return new BigDecimal("10000.00");
            default:
                throw new OperacaoNaoPermitidaException("Tipo de cliente inválido.");
        }
    }
 
    private String gerarNumeroApoliceUnico() {
        return "APOLICE-" + UUID.randomUUID();
    }
 
    private void criarSeguroFraudeAutomatico(CartaoCredito cartaoCredito) {
        Seguro seguro = new Seguro();
        seguro.setNumeroApolice(gerarNumeroApoliceUnico());
        seguro.setTipo(TiposSeguro.SEGURO_FRAUDE);
        seguro.setValor(new BigDecimal("5000.00"));
        seguro.setDataInicio(LocalDate.now().toString());
        seguro.setCartaoCredito(cartaoCredito);
 
        seguroRepository.save(seguro);
    }

    private Cartao cartaoParaAtualizacao(Long id) {
        return cartaoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CartaoNaoEncontradoException("Cartão não encontrado."));
    }

    private CartaoCredito cartaoCreditoParaAtualizacao(Long id) {
        Cartao cartao = cartaoParaAtualizacao(id);
        if (!(cartao instanceof CartaoCredito credito)) {
            throw new OperacaoNaoPermitidaException("A operação exige um cartão de crédito.");
        }
        return credito;
    }

    private CartaoDebito cartaoDebitoParaAtualizacao(Long id) {
        Cartao cartao = cartaoParaAtualizacao(id);
        if (!(cartao instanceof CartaoDebito debito)) {
            throw new OperacaoNaoPermitidaException("A operação exige um cartão de débito.");
        }
        return debito;
    }

    private Conta contaParaAtualizacao(Long id) {
        return contaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ContaNaoEncontradaException("Conta não encontrada."));
    }
}
