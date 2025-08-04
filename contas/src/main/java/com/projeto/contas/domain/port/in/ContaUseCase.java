package com.projeto.contas.domain.port.in;

import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.Transacao;

import java.math.BigDecimal;
import java.util.List;

public interface ContaUseCase {
    Conta criarConta(BigDecimal saldoInicial);
    BigDecimal consultarSaldo(Long idConta);
    void adicionarDinheiro(Long idConta, BigDecimal valor);
    void sacarDinheiro(Long idConta, BigDecimal valor);
    List<Transacao> obterExtrato(Long idConta);
}