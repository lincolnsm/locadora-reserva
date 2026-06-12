package br.ifsp.ads.locadora.application;

import br.ifsp.ads.locadora.domain.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes de unidade para ReservarCarroUseCase (caixa-branca).
 *
 * Recursos de teste utilizados:
 *   DRIVER  — cada método @Test conduz a execução do caso de uso isoladamente.
 *   MOCK    — Mockito cria substitutos das interfaces externas (repositórios e APIs),
 *             impedindo acesso a banco, Detran real ou gateway de pagamento.
 *   STUB    — blocos when(...).thenReturn(...) configuram respostas controladas
 *             nos mocks para cada cenário específico.
 */
@ExtendWith(MockitoExtension.class) // DRIVER: habilita integração JUnit 5 + Mockito
class ReservarCarroUseCaseTest {

    // MOCK: substitutos das dependências externas — isolam o UseCase de infraestrutura real
    @Mock private CarroRepository carroRepository;
    @Mock private ReservaRepository reservaRepository;
    @Mock private ApiDetran apiDetran;
    @Mock private ApiPagamento apiPagamento;
    @Mock private NotificacaoService notificacaoService;

    // DRIVER: instância do objeto sob teste com dependências injetadas pelos mocks acima
    @InjectMocks private ReservarCarroUseCase useCase;

    private Carro carroDisponivel;
    private Condutor condutorValido;
    private Cliente cliente;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    @BeforeEach
    void setUp() {
        // Dados base reutilizados nos testes — datas relativas para não expirar
        carroDisponivel = new Carro(1L, "Toyota Corolla", "ABC-1234", new BigDecimal("150.00"), true);
        condutorValido  = new Condutor(1L, "Joao Silva", "111.222.333-44",
                "00001111222", LocalDate.now().plusYears(2));
        cliente     = new Cliente(1L, "Joao Silva", "111.222.333-44", "joao@email.com");
        dataInicio  = LocalDate.now().plusDays(10);
        dataFim     = dataInicio.plusDays(5); // 5 dias de locação
    }

    // =========================================================================
    // verificarDisponibilidade
    // =========================================================================

    @Test
    @DisplayName("FP: carro disponivel no periodo deve ser retornado")
    void verificarDisponibilidade_carroDisponivel_retornaCarro() {
        // STUB: repositório retorna o carro e confirma disponibilidade
        when(carroRepository.buscarPorModelo("Toyota Corolla")).thenReturn(Optional.of(carroDisponivel));
        when(carroRepository.verificarDisponibilidade(1L, dataInicio, dataFim)).thenReturn(true);

        Carro resultado = useCase.verificarDisponibilidade("Toyota Corolla", dataInicio, dataFim);

        assertEquals(carroDisponivel, resultado);
    }

    @Test
    @DisplayName("FE: carro indisponivel no periodo deve lancar CarroIndisponivelException")
    void verificarDisponibilidade_carroIndisponivel_lancaExcecao() {
        // STUB: carro encontrado mas indisponível no período solicitado
        when(carroRepository.buscarPorModelo("Toyota Corolla")).thenReturn(Optional.of(carroDisponivel));
        when(carroRepository.verificarDisponibilidade(1L, dataInicio, dataFim)).thenReturn(false);

        assertThrows(ReservarCarroUseCase.CarroIndisponivelException.class,
                () -> useCase.verificarDisponibilidade("Toyota Corolla", dataInicio, dataFim));
    }

    @Test
    @DisplayName("FE: modelo inexistente deve lancar IllegalArgumentException")
    void verificarDisponibilidade_modeloNaoEncontrado_lancaExcecao() {
        // STUB: repositório não encontra o modelo
        when(carroRepository.buscarPorModelo("Modelo Inexistente")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> useCase.verificarDisponibilidade("Modelo Inexistente", dataInicio, dataFim));
    }

    // =========================================================================
    // validarCondutorECalcularValor — RN01
    // =========================================================================

    @Test
    @DisplayName("FP/RN01: CNH valida deve retornar valor base (5 dias x R$150 = R$750)")
    void validarCondutor_cnhValida_retornaValorBase() {
        // STUB: Detran aprova a CNH
        when(apiDetran.validarCnh("00001111222")).thenReturn(true);

        BigDecimal resultado = useCase.validarCondutorECalcularValor(
                condutorValido, carroDisponivel, dataInicio, dataFim);

        assertEquals(new BigDecimal("750.00"), resultado);
    }

    @Test
    @DisplayName("FE(4)/RN01: CNH rejeitada pelo Detran deve lancar CnhInvalidaException")
    void validarCondutor_cnhInvalidaDetran_lancaExcecao() {
        // STUB: Detran rejeita a CNH (número não cadastrado)
        when(apiDetran.validarCnh(anyString())).thenReturn(false);

        assertThrows(ReservarCarroUseCase.CnhInvalidaException.class,
                () -> useCase.validarCondutorECalcularValor(
                        condutorValido, carroDisponivel, dataInicio, dataFim));
    }

    @Test
    @DisplayName("FE(4)/RN01: CNH vencida localmente deve lancar CnhInvalidaException")
    void validarCondutor_cnhVencida_lancaExcecao() {
        // STUB: Detran aprova o número mas a validade está expirada
        when(apiDetran.validarCnh(anyString())).thenReturn(true);
        Condutor condutorVencido = new Condutor(2L, "Maria Lima", "222.333.444-55",
                "33334444555", LocalDate.now().minusDays(1));

        assertThrows(ReservarCarroUseCase.CnhInvalidaException.class,
                () -> useCase.validarCondutorECalcularValor(
                        condutorVencido, carroDisponivel, dataInicio, dataFim));
    }

    @Test
    @DisplayName("FE: periodo invalido (dataFim igual a dataInicio) deve lancar IllegalArgumentException")
    void validarCondutor_periodoInvalido_lancaExcecao() {
        when(apiDetran.validarCnh(anyString())).thenReturn(true);

        // Período de 0 dias — inválido
        assertThrows(IllegalArgumentException.class,
                () -> useCase.validarCondutorECalcularValor(
                        condutorValido, carroDisponivel, dataInicio, dataInicio));
    }

    // =========================================================================
    // validarFormaPagamento — RN02
    // =========================================================================

    @Test
    @DisplayName("RN02: PIX com 1 parcela deve ser aceito")
    void validarFormaPagamento_pixUmaParcela_semExcecao() {
        assertDoesNotThrow(() -> useCase.validarFormaPagamento(FormaPagamento.PIX, 1));
    }

    @Test
    @DisplayName("RN02: PIX com mais de 1 parcela deve lancar excecao")
    void validarFormaPagamento_pixMaisDeUmaParcela_lancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.validarFormaPagamento(FormaPagamento.PIX, 2));
    }

    @Test
    @DisplayName("RN02: Cartao credito com 1 parcela (minimo) deve ser aceito")
    void validarFormaPagamento_cartaoUmaParcela_semExcecao() {
        assertDoesNotThrow(() -> useCase.validarFormaPagamento(FormaPagamento.CARTAO_CREDITO, 1));
    }

    @Test
    @DisplayName("RN02: Cartao credito com 5 parcelas (maximo) deve ser aceito")
    void validarFormaPagamento_cartaoCincoParcelas_semExcecao() {
        assertDoesNotThrow(() -> useCase.validarFormaPagamento(FormaPagamento.CARTAO_CREDITO, 5));
    }

    @Test
    @DisplayName("RN02: Cartao credito com 6 parcelas (acima do maximo) deve lancar excecao")
    void validarFormaPagamento_cartaoSeisParcelas_lancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.validarFormaPagamento(FormaPagamento.CARTAO_CREDITO, 6));
    }

    @Test
    @DisplayName("RN02: Cartao credito com 0 parcelas (abaixo do minimo) deve lancar excecao")
    void validarFormaPagamento_cartaoZeroParcelas_lancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> useCase.validarFormaPagamento(FormaPagamento.CARTAO_CREDITO, 0));
    }

    // =========================================================================
    // aplicarDesconto — RN03
    // =========================================================================

    @Test
    @DisplayName("RN03: PIX deve aplicar desconto de 10% (R$750 -> R$675,00)")
    void aplicarDesconto_pix_dezPorCentoDesconto() {
        BigDecimal resultado = useCase.aplicarDesconto(
                new BigDecimal("750.00"), FormaPagamento.PIX, 1);

        assertEquals(new BigDecimal("675.00"), resultado);
    }

    @Test
    @DisplayName("RN03: Cartao a vista (1x) deve aplicar desconto de 5% (R$390 -> R$370,50)")
    void aplicarDesconto_cartaoAVista_cincoPorCentoDesconto() {
        BigDecimal resultado = useCase.aplicarDesconto(
                new BigDecimal("390.00"), FormaPagamento.CARTAO_CREDITO, 1);

        assertEquals(new BigDecimal("370.50"), resultado);
    }

    @Test
    @DisplayName("RN03: Cartao parcelado 2x nao deve aplicar desconto")
    void aplicarDesconto_cartaoParcelado2x_semDesconto() {
        BigDecimal resultado = useCase.aplicarDesconto(
                new BigDecimal("390.00"), FormaPagamento.CARTAO_CREDITO, 2);

        assertEquals(new BigDecimal("390.00"), resultado);
    }

    @Test
    @DisplayName("RN03: Cartao parcelado 5x nao deve aplicar desconto")
    void aplicarDesconto_cartaoParcelado5x_semDesconto() {
        BigDecimal resultado = useCase.aplicarDesconto(
                new BigDecimal("390.00"), FormaPagamento.CARTAO_CREDITO, 5);

        assertEquals(new BigDecimal("390.00"), resultado);
    }

    // =========================================================================
    // confirmarReserva — Fluxo Principal e FE(6)
    // =========================================================================

    @Test
    @DisplayName("FP: pagamento aprovado deve confirmar reserva e notificar cliente")
    void confirmarReserva_pagamentoAprovado_reservaConfirmada() {
        // Reserva que o repositório devolve após salvar (com id gerado)
        Reserva reservaSalva = new Reserva(1L, cliente, carroDisponivel, condutorValido, dataInicio, dataFim);
        reservaSalva.setStatus(StatusReserva.CONFIRMADA);
        reservaSalva.setFormaPagamento(FormaPagamento.PIX);
        reservaSalva.setParcelas(1);
        reservaSalva.setValorTotal(new BigDecimal("675.00"));

        // STUB: gateway de pagamento aprova a transação
        when(apiPagamento.processarPagamento(anyString(), any(), any(), anyInt())).thenReturn(true);
        // STUB: repositório persiste e retorna a reserva com id
        when(reservaRepository.salvar(any())).thenReturn(reservaSalva);

        Reserva resultado = useCase.confirmarReserva(
                cliente, carroDisponivel, condutorValido,
                dataInicio, dataFim, FormaPagamento.PIX, 1, new BigDecimal("750.00"));

        assertEquals(StatusReserva.CONFIRMADA, resultado.getStatus());
        verify(carroRepository).reservar(1L);                          // carro deve ser marcado como reservado
        verify(notificacaoService).enviarConfirmacao(anyString(), any()); // cliente deve ser notificado
    }

    @Test
    @DisplayName("FE(6): pagamento recusado deve lancar PagamentoRecusadoException e nao reservar carro")
    void confirmarReserva_pagamentoRecusado_lancaExcecaoESemReserva() {
        Reserva reservaAuxiliar = new Reserva(1L, cliente, carroDisponivel, condutorValido, dataInicio, dataFim);

        // STUB: gateway de pagamento recusa a transação
        when(apiPagamento.processarPagamento(anyString(), any(), any(), anyInt())).thenReturn(false);
        // STUB: repositório salva a reserva cancelada (chamado antes de lançar a exceção)
        when(reservaRepository.salvar(any())).thenReturn(reservaAuxiliar);

        assertThrows(ReservarCarroUseCase.PagamentoRecusadoException.class,
                () -> useCase.confirmarReserva(
                        cliente, carroDisponivel, condutorValido,
                        dataInicio, dataFim, FormaPagamento.PIX, 1, new BigDecimal("750.00")));

        verify(carroRepository, never()).reservar(any());                   // carro NÃO deve ser reservado
        verify(notificacaoService, never()).enviarConfirmacao(any(), any()); // cliente NÃO deve ser notificado
    }
}
