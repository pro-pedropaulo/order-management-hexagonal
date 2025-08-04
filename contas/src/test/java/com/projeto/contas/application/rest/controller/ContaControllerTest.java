package com.projeto.contas.application.rest.controller;

import com.projeto.contas.application.dto.ContaResponse;
import com.projeto.contas.application.dto.TransacaoResponse;
import com.projeto.contas.application.dto.ValorRequest;
import com.projeto.contas.application.mapper.ContaMapper;
import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.port.in.ContaUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContaControllerTest {

    private final ContaUseCase contaUseCase = mock(ContaUseCase.class);
    private final ContaMapper contaMapper = mock(ContaMapper.class);
    private final ContaController controller = new ContaController(contaUseCase, contaMapper);

    @Test
    @DisplayName("criarConta deve criar conta com saldo inicial informado")
    void criarContaComSaldoInicialInformado() {
        ValorRequest request = new ValorRequest(BigDecimal.TEN);
        Conta conta = new Conta();
        ContaResponse response = new ContaResponse(1L, BigDecimal.TEN);

        when(contaUseCase.criarConta(BigDecimal.TEN)).thenReturn(conta);
        when(contaMapper.toContaResponse(conta)).thenReturn(response);

        ResponseEntity<ContaResponse> result = controller.criarConta(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    @DisplayName("criarConta deve criar conta com saldo zero quando request for nulo")
    void criarContaComRequestNulo() {
        Conta conta = new Conta();
        ContaResponse response = new ContaResponse(1L, BigDecimal.ZERO);

        when(contaUseCase.criarConta(BigDecimal.ZERO)).thenReturn(conta);
        when(contaMapper.toContaResponse(conta)).thenReturn(response);

        ResponseEntity<ContaResponse> result = controller.criarConta(null);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    @DisplayName("getSaldo deve retornar saldo correto da conta")
    void getSaldoRetornaSaldoCorreto() {
        Long id = 1L;
        BigDecimal saldo = new BigDecimal("123.45");

        when(contaUseCase.consultarSaldo(id)).thenReturn(saldo);

        ResponseEntity<ContaResponse> result = controller.getSaldo(id);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(new ContaResponse(id, saldo), result.getBody());
    }

    @Test
    @DisplayName("depositar deve adicionar dinheiro quando valor for positivo")
    void depositarComValorPositivo() {
        Long id = 1L;
        ValorRequest request = new ValorRequest(BigDecimal.ONE);

        ResponseEntity<Void> result = controller.depositar(id, request);

        verify(contaUseCase).adicionarDinheiro(id, BigDecimal.ONE);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("depositar deve lançar exceção quando valor for zero ou negativo")
    void depositarComValorZeroOuNegativo() {
        Long id = 1L;
        ValorRequest requestZero = new ValorRequest(BigDecimal.ZERO);
        ValorRequest requestNegativo = new ValorRequest(BigDecimal.valueOf(-10));

        assertThrows(IllegalArgumentException.class, () -> controller.depositar(id, requestZero));
        assertThrows(IllegalArgumentException.class, () -> controller.depositar(id, requestNegativo));
    }

    @Test
    @DisplayName("sacar deve sacar dinheiro quando valor for positivo")
    void sacarComValorPositivo() {
        Long id = 1L;
        ValorRequest request = new ValorRequest(BigDecimal.ONE);

        ResponseEntity<Void> result = controller.sacar(id, request);

        verify(contaUseCase).sacarDinheiro(id, BigDecimal.ONE);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    @DisplayName("sacar deve lançar exceção quando valor for zero ou negativo")
    void sacarComValorZeroOuNegativo() {
        Long id = 1L;
        ValorRequest requestZero = new ValorRequest(BigDecimal.ZERO);
        ValorRequest requestNegativo = new ValorRequest(BigDecimal.valueOf(-5));

        assertThrows(IllegalArgumentException.class, () -> controller.sacar(id, requestZero));
        assertThrows(IllegalArgumentException.class, () -> controller.sacar(id, requestNegativo));
    }

    @Test
    @DisplayName("getExtrato deve retornar lista de transações")
    void getExtratoRetornaTransacoes() {
        Long id = 1L;
        List<TransacaoResponse> responses = List.of(new TransacaoResponse(null, null, null, null));
        when(contaUseCase.obterExtrato(id)).thenReturn(Collections.emptyList());
        when(contaMapper.toTransacaoResponseList(Collections.emptyList())).thenReturn(responses);

        ResponseEntity<List<TransacaoResponse>> result = controller.getExtrato(id);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(responses, result.getBody());
    }
}