package com.projeto.contas.infrastructure.repository;

import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.Transacao;
import com.projeto.contas.domain.port.out.ContaRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class H2ContaRepository implements ContaRepositoryPort {

    private final SpringDataH2ContaRepository springRepository;

    @Override
    public Conta salvar(Conta conta) {
        return springRepository.save(conta);
    }

    @Override
    public Optional<Conta> buscarPorId(Long id) {
        return springRepository.encontrarPorId(id);
    }

    @Override
    public List<Transacao> buscarTransacoesPorContaId(Long idConta) {
        return springRepository.encontrarTransacoesPorContaId(idConta);
    }
}