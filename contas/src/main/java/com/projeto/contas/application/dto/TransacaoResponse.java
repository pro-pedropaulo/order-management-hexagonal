package com.projeto.contas.application.dto;

import com.projeto.contas.domain.model.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransacaoResponse(
        Long id,
        LocalDateTime dataHora,
        TipoTransacao tipo,
        BigDecimal valor
) {}