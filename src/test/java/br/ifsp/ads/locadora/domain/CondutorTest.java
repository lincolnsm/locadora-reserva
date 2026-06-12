package br.ifsp.ads.locadora.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de unidade para a entidade Condutor (caixa-branca).
 *
 * DRIVER: classe de teste pura — não possui dependências externas.
 * Testa diretamente o comportamento de isCnhValida() conforme RN01.
 */
class CondutorTest {

    @Test
    @DisplayName("RN01: CNH com validade futura deve ser considerada valida")
    void isCnhValida_dataFutura_retornaTrue() {
        Condutor condutor = new Condutor(1L, "Joao Silva", "111.222.333-44",
                "00001111222", LocalDate.now().plusYears(1));

        assertTrue(condutor.isCnhValida());
    }

    @Test
    @DisplayName("RN01: CNH com validade vencida deve ser considerada invalida")
    void isCnhValida_dataPassada_retornaFalse() {
        Condutor condutor = new Condutor(2L, "Maria Lima", "222.333.444-55",
                "33334444555", LocalDate.now().minusDays(1));

        assertFalse(condutor.isCnhValida());
    }

    @Test
    @DisplayName("RN01: CNH com validade nula deve ser considerada invalida")
    void isCnhValida_validadeNula_retornaFalse() {
        Condutor condutor = new Condutor(3L, "Pedro Costa", "333.444.555-66",
                "99998888777", null);

        assertFalse(condutor.isCnhValida());
    }

    @Test
    @DisplayName("RN01: CNH com validade igual a hoje deve ser invalida (isAfter exclui o dia atual)")
    void isCnhValida_dataHoje_retornaFalse() {
        Condutor condutor = new Condutor(4L, "Ana Souza", "444.555.666-77",
                "00001111222", LocalDate.now());

        assertFalse(condutor.isCnhValida());
    }
}
