package com.projeto.contas.infrastructure.repository;

import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataH2ContaRepository extends JpaRepository<Conta, Long> {

    @Query("SELECT c FROM Conta c WHERE c.id = :id")
    Optional<Conta> encontrarPorId(@Param("id") Long id);

    @Query("SELECT t FROM Transacao t WHERE t.conta.id = :idConta ORDER BY t.dataHora DESC")
    List<Transacao> encontrarTransacoesPorContaId(@Param("idConta") Long idConta);
}