package com.projeto.contas.domain.service;

import com.projeto.contas.application.exception.ContaNaoEncontradaException;
import com.projeto.contas.application.exception.SaldoInsuficienteException;
import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.TipoTransacao;
import com.projeto.contas.domain.model.Transacao;
import com.projeto.contas.domain.port.in.ContaUseCase;
import com.projeto.contas.domain.port.out.ContaRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContaServiceImpl implements ContaUseCase {

    private final ContaRepositoryPort contaRepositoryPort;

    @Override
    @Transactional
    public Conta criarConta(BigDecimal saldoInicial) {
        log.info("Criando nova conta com saldo inicial de {}", saldoInicial);
        Conta novaConta = new Conta(saldoInicial);
        return contaRepositoryPort.salvar(novaConta);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal consultarSaldo(Long idConta) {
        log.info("Consultando saldo da conta ID: {}", idConta);
        Conta conta = buscarContaOuLancarExcecao(idConta);
        return conta.getSaldo();
    }

    @Override
    @Transactional
    public void adicionarDinheiro(Long idConta, BigDecimal valor) {
        log.info("Adicionando R${} para a conta ID: {}", valor, idConta);
        Conta conta = buscarContaOuLancarExcecao(idConta);
        conta.setSaldo(conta.getSaldo().add(valor));
        conta.getTransacoes().add(new Transacao(conta, TipoTransacao.DEPOSITO, valor));
        contaRepositoryPort.salvar(conta);
        log.info("Depósito de R${} realizado com sucesso para a conta ID: {}", valor, idConta);
    }

    @Override
    @Transactional
    public void sacarDinheiro(Long idConta, BigDecimal valor) {
        log.info("Tentando sacar R${} da conta ID: {}", valor, idConta);
        Conta conta = buscarContaOuLancarExcecao(idConta);
        if (conta.getSaldo().compareTo(valor) < 0) {
            log.error("Saldo insuficiente na conta ID: {}. Saldo atual: {}, Valor da tentativa: {}", idConta, conta.getSaldo(), valor);
            throw new SaldoInsuficienteException("Saldo insuficiente para realizar o saque.");
        }
        conta.setSaldo(conta.getSaldo().subtract(valor));
        conta.getTransacoes().add(new Transacao(conta, TipoTransacao.SAQUE, valor));
        contaRepositoryPort.salvar(conta);
        log.info("Saque de R${} realizado com sucesso da conta ID: {}", valor, idConta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Transacao> obterExtrato(Long idConta) {
        log.info("Obtendo extrato para a conta ID: {}", idConta);
        buscarContaOuLancarExcecao(idConta);
        return contaRepositoryPort.buscarTransacoesPorContaId(idConta);
    }

    private Conta buscarContaOuLancarExcecao(Long idConta) {
        return contaRepositoryPort.buscarPorId(idConta)
                .orElseThrow(() -> {
                    log.error("Conta com ID: {} não encontrada.", idConta);
                    return new ContaNaoEncontradaException("Conta não encontrada.");
                });
    }
}