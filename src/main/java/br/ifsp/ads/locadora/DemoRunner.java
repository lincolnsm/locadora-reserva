package br.ifsp.ads.locadora;

import br.ifsp.ads.locadora.application.ReservarCarroUseCase;
import br.ifsp.ads.locadora.domain.*;
import br.ifsp.ads.locadora.infrastructure.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DemoRunner {

    public static void run() {
        Cliente cliente = new Cliente(1L, "Joao da Silva", "111.222.333-44", "joao@email.com");

        cenario1_PixAvista(cliente);
        cenario2_CartaoParcelado(cliente);
        cenario3_OutroCondutor(cliente);
        cenario4_CnhInvalida(cliente);
        cenario5_CarroIndisponivel(cliente);
        cenario6_ParcelasInvalidas();
    }

    private static ReservarCarroUseCase novoUseCase() {
        return new ReservarCarroUseCase(
                new CarroRepositoryMock(),
                new ReservaRepositoryMock(),
                new ApiDetranMock(),
                new ApiPagamentoMock(),
                new NotificacaoServiceMock());
    }

    // Cenario 1: Fluxo principal - Pix a vista (RN03: 10% desconto)
    // Toyota Corolla, 5 dias x R$150 = R$750 base -> R$675 final
    private static void cenario1_PixAvista(Cliente cliente) {
        titulo("CENARIO 1 | Fluxo Principal - Pix a vista (RN03: 10% desconto)");
        ReservarCarroUseCase uc = novoUseCase();
        try {
            LocalDate ini = LocalDate.of(2026, 7, 1);
            LocalDate fim = LocalDate.of(2026, 7, 6);
            Carro carro = uc.verificarDisponibilidade("Toyota Corolla", ini, fim);
            Condutor condutor = new Condutor(1L, cliente.getNome(), cliente.getCpf(),
                    "00001111222", LocalDate.of(2028, 12, 31));
            BigDecimal base = uc.validarCondutorECalcularValor(condutor, carro, ini, fim);
            System.out.println("  Valor base : R$" + base);
            Reserva r = uc.confirmarReserva(cliente, carro, condutor, ini, fim,
                    FormaPagamento.PIX, 1, base);
            System.out.println("  Status     : " + r.getStatus());
            System.out.println("  Valor final: R$" + r.getValorTotal() + " (10% de desconto aplicado)");
        } catch (Exception e) {
            System.out.println("  FALHA inesperada: " + e.getMessage());
        }
    }

    // Cenario 2: Fluxo principal - Cartao parcelado 3x (RN03: sem desconto)
    // Honda Civic, 3 dias x R$130 = R$390 base -> R$390 final
    private static void cenario2_CartaoParcelado(Cliente cliente) {
        titulo("CENARIO 2 | Fluxo Principal - Cartao 3x (RN03: sem desconto)");
        ReservarCarroUseCase uc = novoUseCase();
        try {
            LocalDate ini = LocalDate.of(2026, 7, 10);
            LocalDate fim = LocalDate.of(2026, 7, 13);
            Carro carro = uc.verificarDisponibilidade("Honda Civic", ini, fim);
            Condutor condutor = new Condutor(1L, cliente.getNome(), cliente.getCpf(),
                    "00001111222", LocalDate.of(2028, 12, 31));
            BigDecimal base = uc.validarCondutorECalcularValor(condutor, carro, ini, fim);
            System.out.println("  Valor base : R$" + base);
            Reserva r = uc.confirmarReserva(cliente, carro, condutor, ini, fim,
                    FormaPagamento.CARTAO_CREDITO, 3, base);
            System.out.println("  Status     : " + r.getStatus());
            System.out.println("  Valor final: R$" + r.getValorTotal() + " em " + r.getParcelas() + "x (sem desconto)");
        } catch (Exception e) {
            System.out.println("  FALHA inesperada: " + e.getMessage());
        }
    }

    // Cenario 3: Fluxo alternativo - outro condutor, cartao a vista (RN03: 5% desconto)
    // Honda Civic, 2 dias x R$130 = R$260 base -> R$247 final
    private static void cenario3_OutroCondutor(Cliente cliente) {
        titulo("CENARIO 3 | Fluxo Alternativo - Outro condutor + Cartao a vista (RN03: 5% desconto)");
        ReservarCarroUseCase uc = novoUseCase();
        try {
            LocalDate ini = LocalDate.of(2026, 7, 20);
            LocalDate fim = LocalDate.of(2026, 7, 22);
            Carro carro = uc.verificarDisponibilidade("Honda Civic", ini, fim);
            Condutor outro = new Condutor(99L, "Ana Souza", "555.666.777-88",
                    "33334444555", LocalDate.of(2027, 6, 30));
            System.out.println("  Condutor   : " + outro.getNome() + " | CNH: " + outro.getNumeroCnh());
            BigDecimal base = uc.validarCondutorECalcularValor(outro, carro, ini, fim);
            System.out.println("  Valor base : R$" + base);
            Reserva r = uc.confirmarReserva(cliente, carro, outro, ini, fim,
                    FormaPagamento.CARTAO_CREDITO, 1, base);
            System.out.println("  Status     : " + r.getStatus());
            System.out.println("  Valor final: R$" + r.getValorTotal() + " (5% de desconto aplicado)");
        } catch (Exception e) {
            System.out.println("  FALHA inesperada: " + e.getMessage());
        }
    }

    // Cenario 4: Fluxo de excecao (4) - CNH invalida (RN01)
    private static void cenario4_CnhInvalida(Cliente cliente) {
        titulo("CENARIO 4 | Excecao (4) - CNH invalida (RN01)");
        ReservarCarroUseCase uc = novoUseCase();
        try {
            LocalDate ini = LocalDate.of(2026, 8, 1);
            LocalDate fim = LocalDate.of(2026, 8, 3);
            Carro carro = uc.verificarDisponibilidade("Honda Civic", ini, fim);
            Condutor semCnh = new Condutor(50L, "Pedro Lima", "777.888.999-00",
                    "CNH_INVALIDA_000", LocalDate.of(2027, 1, 1));
            uc.validarCondutorECalcularValor(semCnh, carro, ini, fim);
            System.out.println("  FALHA: deveria ter lancado excecao de CNH invalida!");
        } catch (ReservarCarroUseCase.CnhInvalidaException e) {
            System.out.println("  RESULTADO ESPERADO (excecao): " + e.getMessage());
        }
    }

    // Cenario 5: Excecao - carro indisponivel (Volkswagen Polo)
    private static void cenario5_CarroIndisponivel(Cliente cliente) {
        titulo("CENARIO 5 | Excecao - Carro indisponivel (Volkswagen Polo)");
        ReservarCarroUseCase uc = novoUseCase();
        try {
            uc.verificarDisponibilidade("Volkswagen Polo",
                    LocalDate.of(2026, 8, 10), LocalDate.of(2026, 8, 12));
            System.out.println("  FALHA: deveria ter lancado excecao de carro indisponivel!");
        } catch (ReservarCarroUseCase.CarroIndisponivelException e) {
            System.out.println("  RESULTADO ESPERADO (excecao): " + e.getMessage());
        }
    }

    // Cenario 6: RN02 - cartao com 6 parcelas (invalido, maximo 5)
    private static void cenario6_ParcelasInvalidas() {
        titulo("CENARIO 6 | RN02 - Cartao com 6 parcelas (invalido, maximo 5)");
        ReservarCarroUseCase uc = novoUseCase();
        try {
            uc.validarFormaPagamento(FormaPagamento.CARTAO_CREDITO, 6);
            System.out.println("  FALHA: deveria ter lancado excecao de parcelas invalidas!");
        } catch (IllegalArgumentException e) {
            System.out.println("  RESULTADO ESPERADO (excecao): " + e.getMessage());
        }
    }

    private static void titulo(String texto) {
        System.out.println("\n==============================================");
        System.out.println("  " + texto);
        System.out.println("==============================================");
    }
}
