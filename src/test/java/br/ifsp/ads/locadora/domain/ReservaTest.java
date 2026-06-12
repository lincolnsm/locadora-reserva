package br.ifsp.ads.locadora.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de unidade para a entidade Reserva (caixa-branca).
 *
 * DRIVER: classe de teste sem dependências externas.
 * Testa atributos, status e o cálculo de dias da entidade Reserva.
 */
class ReservaTest {

    private Cliente cliente;
    private Carro carro;
    private Condutor condutor;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    @BeforeEach
    void setUp() {
        cliente    = new Cliente(1L, "Joao Silva", "111.222.333-44", "joao@email.com");
        carro      = new Carro(1L, "Toyota Corolla", "ABC-1234", new BigDecimal("150.00"), true);
        condutor   = new Condutor(1L, "Joao Silva", "111.222.333-44",
                "00001111222", LocalDate.now().plusYears(2));
        dataInicio = LocalDate.now().plusDays(10);
        dataFim    = dataInicio.plusDays(5);
    }

    @Test
    @DisplayName("Reserva recém-criada deve ter status PENDENTE")
    void novaReserva_statusInicial_deveSer_PENDENTE() {
        Reserva reserva = new Reserva(1L, cliente, carro, condutor, dataInicio, dataFim);

        assertEquals(StatusReserva.PENDENTE, reserva.getStatus());
    }

    @Test
    @DisplayName("getNumeroDias deve retornar a diferenca correta entre dataFim e dataInicio")
    void getNumeroDias_periodoValido_retornaDiasCorretos() {
        Reserva reserva = new Reserva(1L, cliente, carro, condutor, dataInicio, dataFim);

        // 5 dias de diferença
        assertEquals(5, reserva.getNumeroDias());
    }

    @Test
    @DisplayName("Status deve ser alterado para CONFIRMADA apos setStatus")
    void setStatus_confirmada_statusAtualizado() {
        Reserva reserva = new Reserva(1L, cliente, carro, condutor, dataInicio, dataFim);

        reserva.setStatus(StatusReserva.CONFIRMADA);

        assertEquals(StatusReserva.CONFIRMADA, reserva.getStatus());
    }

    @Test
    @DisplayName("Status deve ser alterado para CANCELADA apos setStatus")
    void setStatus_cancelada_statusAtualizado() {
        Reserva reserva = new Reserva(1L, cliente, carro, condutor, dataInicio, dataFim);

        reserva.setStatus(StatusReserva.CANCELADA);

        assertEquals(StatusReserva.CANCELADA, reserva.getStatus());
    }

    @Test
    @DisplayName("Valor total deve ser armazenado e recuperado corretamente")
    void setValorTotal_valorArmazenado_corretamente() {
        Reserva reserva = new Reserva(1L, cliente, carro, condutor, dataInicio, dataFim);
        BigDecimal valorEsperado = new BigDecimal("675.00");

        reserva.setValorTotal(valorEsperado);

        assertEquals(valorEsperado, reserva.getValorTotal());
    }
}
