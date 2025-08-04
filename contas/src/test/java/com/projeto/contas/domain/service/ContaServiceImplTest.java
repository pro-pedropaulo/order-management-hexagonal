package com.projeto.contas.domain.service;

import com.projeto.contas.application.exception.ContaNaoEncontradaException;
import com.projeto.contas.application.exception.SaldoInsuficienteException;
import com.projeto.contas.domain.model.Conta;
import com.projeto.contas.domain.model.TipoTransacao;
import com.projeto.contas.domain.model.Transacao;
import com.projeto.contas.domain.port.out.ContaRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContaServiceImplTest {

    @Mock
    private ContaRepositoryPort contaRepositoryPort;

    @InjectMocks
    private ContaServiceImpl contaService;

    @Captor
    public ArgumentCaptor<Conta> contaCaptor;

    @Test
    @DisplayName("Deve criar uma conta sem saldo inicial")
    public void deveCriarContaSemSaldoInicial() {
        var saldoInicial = BigDecimal.ZERO;

        contaService.criarConta(saldoInicial);

        verify(contaRepositoryPort).salvar(contaCaptor.capture());

        Conta contaSalva = contaCaptor.getValue();

        assertThat(contaSalva).isNotNull();
        assertThat(contaSalva.getSaldo()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Deve criar uma conta com saldo inicial")
    public void deveCriarContaComSaldoInicial() {
        var saldoInicial = BigDecimal.valueOf(1000);

        when(contaRepositoryPort.salvar(any(Conta.class))).thenReturn(new Conta(saldoInicial));

        contaService.criarConta(saldoInicial);

        verify(contaRepositoryPort).salvar(contaCaptor.capture());

        Conta contaSalva = contaCaptor.getValue();

        assertThat(contaSalva).isNotNull();
        assertThat(contaSalva.getSaldo()).isEqualByComparingTo(saldoInicial);
    }

    @Test
    @DisplayName("Deve consultar saldo de uma conta existente")
    public void deveConsultarSaldoContaExistente() {
        Long idConta = 1L;
        BigDecimal saldo = BigDecimal.valueOf(500);
        Conta conta = new Conta(saldo);
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.of(conta));

        BigDecimal saldoRetornado = contaService.consultarSaldo(idConta);

        assertThat(saldoRetornado).isEqualByComparingTo(saldo);
    }

    @Test
    @DisplayName("Deve lançar exceção ao consultar saldo de conta inexistente")
    public void deveLancarExcecaoAoConsultarSaldoContaInexistente() {
        Long idConta = 2L;
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> contaService.consultarSaldo(idConta))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }

    @Test
    @DisplayName("Deve adicionar dinheiro em conta existente")
    public void deveAdicionarDinheiroContaExistente() {
        Long idConta = 3L;
        BigDecimal saldoInicial = BigDecimal.valueOf(100);
        BigDecimal valorAdicionar = BigDecimal.valueOf(50);
        Conta conta = new Conta(saldoInicial);
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.of(conta));

        contaService.adicionarDinheiro(idConta, valorAdicionar);

        verify(contaRepositoryPort).salvar(contaCaptor.capture());
        Conta contaSalva = contaCaptor.getValue();
        assertThat(contaSalva.getSaldo()).isEqualByComparingTo(saldoInicial.add(valorAdicionar));
        assertThat(contaSalva.getTransacoes()).hasSize(1);
        assertThat(contaSalva.getTransacoes().get(0).getTipo()).isEqualTo(TipoTransacao.DEPOSITO);
    }

    @Test
    @DisplayName("Deve lançar exceção ao adicionar dinheiro em conta inexistente")
    public void deveLancarExcecaoAoAdicionarDinheiroContaInexistente() {
        Long idConta = 4L;
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> contaService.adicionarDinheiro(idConta, BigDecimal.TEN))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }

    @Test
    @DisplayName("Deve sacar dinheiro de conta com saldo suficiente")
    public void deveSacarDinheiroContaComSaldoSuficiente() {
        Long idConta = 5L;
        BigDecimal saldoInicial = BigDecimal.valueOf(200);
        BigDecimal valorSaque = BigDecimal.valueOf(100);
        Conta conta = new Conta(saldoInicial);
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.of(conta));

        contaService.sacarDinheiro(idConta, valorSaque);

        verify(contaRepositoryPort).salvar(contaCaptor.capture());
        Conta contaSalva = contaCaptor.getValue();
        assertThat(contaSalva.getSaldo()).isEqualByComparingTo(saldoInicial.subtract(valorSaque));
        assertThat(contaSalva.getTransacoes()).hasSize(1);
        assertThat(contaSalva.getTransacoes().get(0).getTipo()).isEqualTo(TipoTransacao.SAQUE);
    }

    @Test
    @DisplayName("Deve lançar exceção ao sacar dinheiro de conta com saldo insuficiente")
    public void deveLancarExcecaoAoSacarDinheiroComSaldoInsuficiente() {
        Long idConta = 6L;
        BigDecimal saldoInicial = BigDecimal.valueOf(50);
        BigDecimal valorSaque = BigDecimal.valueOf(100);
        Conta conta = new Conta(saldoInicial);
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.of(conta));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> contaService.sacarDinheiro(idConta, valorSaque))
                .isInstanceOf(SaldoInsuficienteException.class);
    }

    @Test
    @DisplayName("Deve lançar exceção ao sacar dinheiro de conta inexistente")
    public void deveLancarExcecaoAoSacarDinheiroContaInexistente() {
        Long idConta = 7L;
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> contaService.sacarDinheiro(idConta, BigDecimal.TEN))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }

    @Test
    @DisplayName("Deve obter extrato de conta existente")
    public void deveObterExtratoContaExistente() {
        Long idConta = 8L;
        Conta conta = new Conta(BigDecimal.valueOf(300));
        List<Transacao> transacoes = List.of(
                new Transacao(conta, TipoTransacao.DEPOSITO, BigDecimal.valueOf(100)),
                new Transacao(conta, TipoTransacao.SAQUE, BigDecimal.valueOf(50))
        );
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.of(conta));
        when(contaRepositoryPort.buscarTransacoesPorContaId(idConta)).thenReturn(transacoes);

        List<Transacao> extrato = contaService.obterExtrato(idConta);

        assertThat(extrato).hasSize(2);
        assertThat(extrato.get(0).getTipo()).isEqualTo(TipoTransacao.DEPOSITO);
        assertThat(extrato.get(1).getTipo()).isEqualTo(TipoTransacao.SAQUE);
    }

    @Test
    @DisplayName("Deve lançar exceção ao obter extrato de conta inexistente")
    public void deveLancarExcecaoAoObterExtratoContaInexistente() {
        Long idConta = 9L;
        when(contaRepositoryPort.buscarPorId(idConta)).thenReturn(java.util.Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> contaService.obterExtrato(idConta))
                .isInstanceOf(ContaNaoEncontradaException.class);
    }


}
