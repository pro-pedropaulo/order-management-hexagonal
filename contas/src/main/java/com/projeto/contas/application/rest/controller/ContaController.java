package com.projeto.contas.application.rest.controller;

import com.projeto.contas.application.dto.ContaResponse;
import com.projeto.contas.application.dto.TransacaoResponse;
import com.projeto.contas.application.dto.ValorRequest;
import com.projeto.contas.application.mapper.ContaMapper;
import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.port.in.ContaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/contas")
@RequiredArgsConstructor
public class ContaController {

    private final ContaUseCase contaUseCase;
    private final ContaMapper contaMapper;

    @PostMapping
    public ResponseEntity<ContaResponse> criarConta(@RequestBody(required = false) ValorRequest request) {
        BigDecimal saldoInicial = Optional.ofNullable(request).map(ValorRequest::valor).orElse(BigDecimal.ZERO);
        Conta conta = contaUseCase.criarConta(saldoInicial);
        return new ResponseEntity<>(contaMapper.toContaResponse(conta), HttpStatus.CREATED);
    }

    @GetMapping("/{id}/saldo")
    public ResponseEntity<ContaResponse> getSaldo(@PathVariable Long id) {
        BigDecimal saldo = contaUseCase.consultarSaldo(id);
        return ResponseEntity.ok(new ContaResponse(id, saldo));
    }

    @PostMapping("/{id}/depositar")
    public ResponseEntity<Void> depositar(@PathVariable Long id, @RequestBody ValorRequest request) {
        if(request.valor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException();
        }
        contaUseCase.adicionarDinheiro(id, request.valor());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/sacar")
    public ResponseEntity<Void> sacar(@PathVariable Long id, @RequestBody ValorRequest request) {
        if(request.valor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException();
        }
        contaUseCase.sacarDinheiro(id, request.valor());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/extrato")
    public ResponseEntity<List<TransacaoResponse>> getExtrato(@PathVariable Long id) {
        List<TransacaoResponse> extrato = contaMapper.toTransacaoResponseList(contaUseCase.obterExtrato(id));
        return ResponseEntity.ok(extrato);
    }
}