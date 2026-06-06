package br.ifsp.ads.locadora;

import br.ifsp.ads.locadora.application.ReservarCarroUseCase;
import br.ifsp.ads.locadora.domain.*;
import br.ifsp.ads.locadora.infrastructure.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            DemoRunner.run();
            return;
        }
        CarroRepositoryMock carroRepo = new CarroRepositoryMock();
        ReservaRepositoryMock reservaRepo = new ReservaRepositoryMock();
        ApiDetranMock apiDetran = new ApiDetranMock();
        ApiPagamentoMock apiPagamento = new ApiPagamentoMock();
        NotificacaoServiceMock notificacao = new NotificacaoServiceMock();

        ReservarCarroUseCase useCase = new ReservarCarroUseCase(
                carroRepo, reservaRepo, apiDetran, apiPagamento, notificacao);

        Scanner sc = new Scanner(System.in);

        System.out.println("==============================================");
        System.out.println("   SISTEMA DE RESERVA DE CARROS - IFSP ADS   ");
        System.out.println("==============================================");

        // Pre-condicao: cliente identificado (dados mockados)
        Cliente cliente = new Cliente(1L, "Joao da Silva", "111.222.333-44", "joao@email.com");
        System.out.println("Cliente identificado: " + cliente.getNome() + "\n");

        // Passo 1: escolha de periodo e modelo
        System.out.println("Carros disponiveis:");
        carroRepo.listarTodos().forEach(c ->
                System.out.printf("  - %-20s | R$ %.2f/dia | %s%n",
                        c.getModelo(), c.getValorDiaria(),
                        c.isDisponivel() ? "Disponivel" : "Indisponivel"));

        System.out.print("\nModelo do carro desejado: ");
        String modelo = sc.nextLine().trim();
        LocalDate dataInicio = lerData(sc, "Data inicio (dd/MM/yyyy): ");
        LocalDate dataFim    = lerData(sc, "Data fim    (dd/MM/yyyy): ");

        // Passo 2: verificar disponibilidade
        Carro carro;
        try {
            carro = useCase.verificarDisponibilidade(modelo, dataInicio, dataFim);
            System.out.println("\nCarro disponivel: " + carro.getModelo()
                    + " | Diaria: R$ " + carro.getValorDiaria());
        } catch (Exception e) {
            System.out.println("\nErro: " + e.getMessage());
            return;
        }

        // Passo 3: confirmar reserva e dados do condutor
        System.out.print("\nVoce sera o condutor? (s/n): ");
        String resp = sc.nextLine().trim();

        Condutor condutor;
        if (resp.equalsIgnoreCase("n")) {
            // Fluxo Alternativo (3): outro condutor
            System.out.print("Nome do outro condutor: ");
            String nome = sc.nextLine().trim();
            System.out.print("CPF: ");
            String cpf = sc.nextLine().trim();
            System.out.print("Numero da CNH: ");
            String cnh = sc.nextLine().trim();
            LocalDate validade = lerData(sc, "Validade da CNH (dd/MM/yyyy): ");
            condutor = new Condutor(2L, nome, cpf, cnh, validade);
        } else {
            condutor = new Condutor(1L, cliente.getNome(), cliente.getCpf(),
                    "00001111222", LocalDate.of(2028, 12, 31));
        }

        // Passo 4: validar CNH e calcular valor
        BigDecimal valorBase;
        try {
            valorBase = useCase.validarCondutorECalcularValor(condutor, carro, dataInicio, dataFim);
            System.out.printf("\nValor base da reserva: R$ %.2f%n", valorBase);
        } catch (Exception e) {
            System.out.println("\nErro: " + e.getMessage());
            return;
        }

        // Passo 5: forma de pagamento
        System.out.println("\nFormas de pagamento:");
        System.out.println("  1 - Pix a vista          (10% de desconto)");
        System.out.println("  2 - Cartao a vista        (5% de desconto)");
        System.out.println("  3 - Cartao parcelado      (sem desconto, ate 5x)");
        System.out.print("Escolha: ");
        int opcao = lerInteiro(sc);

        FormaPagamento formaPagamento;
        int parcelas;
        switch (opcao) {
            case 1 -> { formaPagamento = FormaPagamento.PIX;           parcelas = 1; }
            case 2 -> { formaPagamento = FormaPagamento.CARTAO_CREDITO; parcelas = 1; }
            case 3 -> {
                formaPagamento = FormaPagamento.CARTAO_CREDITO;
                System.out.print("Numero de parcelas (1-5): ");
                parcelas = lerInteiro(sc);
            }
            default -> { System.out.println("Opcao invalida."); return; }
        }

        // Passo 6: processar e confirmar
        try {
            Reserva reserva = useCase.confirmarReserva(
                    cliente, carro, condutor, dataInicio, dataFim,
                    formaPagamento, parcelas, valorBase);

            System.out.println("\n==============================================");
            System.out.println("        RESERVA CONFIRMADA COM SUCESSO!       ");
            System.out.println("==============================================");
            System.out.println(reserva);
        } catch (Exception e) {
            System.out.println("\nErro ao confirmar reserva: " + e.getMessage());
        }
    }

    private static LocalDate lerData(Scanner sc, String msg) {
        while (true) {
            System.out.print(msg);
            try { return LocalDate.parse(sc.nextLine().trim(), FMT); }
            catch (DateTimeParseException e) { System.out.println("  Formato invalido. Use dd/MM/yyyy."); }
        }
    }

    private static int lerInteiro(Scanner sc) {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("  Valor invalido. Informe um numero: "); }
        }
    }
}
