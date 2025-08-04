package com.projeto.contas.application.mapper;

import com.projeto.contas.application.dto.ContaResponse;
import com.projeto.contas.application.dto.TransacaoResponse;
import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.Transacao;
import org.mapstruct.Mapper;
import org.springframework.web.bind.annotation.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContaMapper {
    ContaResponse toContaResponse(Conta conta);

    TransacaoResponse toTransacaoResponse(Transacao transacao);

    List<TransacaoResponse> toTransacaoResponseList(List<Transacao> transacoes);
}