package com.projeto.contas.application.dto;

import java.math.BigDecimal;

public record ContaResponse(Long id, BigDecimal saldo) {}