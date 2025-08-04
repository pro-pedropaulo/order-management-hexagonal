package com.projeto.contas.domain.port.out;

import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.Transacao;

import java.util.List;
import java.util.Optional;

public interface ContaRepositoryPort {
    Conta salvar(Conta conta);
    Optional<Conta> buscarPorId(Long id);
    List<Transacao> buscarTransacoesPorContaId(Long idConta);
}