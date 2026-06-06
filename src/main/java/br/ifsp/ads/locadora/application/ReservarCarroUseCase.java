package br.ifsp.ads.locadora.application;

import br.ifsp.ads.locadora.domain.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Orquestra o caso de uso "Reservar Carro" conforme fluxo principal,
 * fluxos alternativos, fluxos de excecao e regras de negocio RN01-RN03.
 */
public class ReservarCarroUseCase {

    private final CarroRepository carroRepository;
    private final ReservaRepository reservaRepository;
    private final ApiDetran apiDetran;
    private final ApiPagamento apiPagamento;
    private final NotificacaoService notificacaoService;

    public ReservarCarroUseCase(CarroRepository carroRepository,
                                ReservaRepository reservaRepository,
                                ApiDetran apiDetran,
                                ApiPagamento apiPagamento,
                                NotificacaoService notificacaoService) {
        this.carroRepository = carroRepository;
        this.reservaRepository = reservaRepository;
        this.apiDetran = apiDetran;
        this.apiPagamento = apiPagamento;
        this.notificacaoService = notificacaoService;
    }

    // Passos 1+2: verificar disponibilidade
    public Carro verificarDisponibilidade(String modelo, LocalDate dataInicio, LocalDate dataFim) {
        Carro carro = carroRepository.buscarPorModelo(modelo)
                .orElseThrow(() -> new IllegalArgumentException("Modelo nao encontrado: " + modelo));
        boolean disponivel = carroRepository.verificarDisponibilidade(carro.getId(), dataInicio, dataFim);
        if (!disponivel) {
            throw new CarroIndisponivelException("Carro indisponivel para o periodo solicitado.");
        }
        return carro;
    }

    // Passo 4: validar CNH (RN01) e calcular valor base
    public BigDecimal validarCondutorECalcularValor(Condutor condutor, Carro carro,
                                                    LocalDate dataInicio, LocalDate dataFim) {
        // Fluxo de Excecao (4) / RN01
        boolean cnhValidaDetran = apiDetran.validarCnh(condutor.getNumeroCnh());
        if (!cnhValidaDetran || !condutor.isCnhValida()) {
            throw new CnhInvalidaException("CNH invalida ou vencida: " + condutor.getNumeroCnh());
        }
        long dias = dataInicio.until(dataFim).getDays();
        if (dias <= 0) {
            throw new IllegalArgumentException("Periodo de locacao invalido.");
        }
        return carro.getValorDiaria().multiply(BigDecimal.valueOf(dias));
    }

    // Passos 5+6: confirmar pagamento e finalizar reserva
    public Reserva confirmarReserva(Cliente cliente, Carro carro, Condutor condutor,
                                    LocalDate dataInicio, LocalDate dataFim,
                                    FormaPagamento formaPagamento, int parcelas,
                                    BigDecimal valorBase) {
        // RN02
        validarFormaPagamento(formaPagamento, parcelas);
        // RN03
        BigDecimal valorFinal = aplicarDesconto(valorBase, formaPagamento, parcelas);

        Reserva reserva = new Reserva(null, cliente, carro, condutor, dataInicio, dataFim);
        reserva.setFormaPagamento(formaPagamento);
        reserva.setParcelas(parcelas);
        reserva.setValorTotal(valorFinal);

        // Fluxo de Excecao (6)
        boolean pagamentoAprovado = apiPagamento.processarPagamento(
                cliente.getEmail(), valorFinal, formaPagamento, parcelas);
        if (!pagamentoAprovado) {
            reserva.setStatus(StatusReserva.CANCELADA);
            reservaRepository.salvar(reserva);
            throw new PagamentoRecusadoException("Pagamento nao aprovado. Reserva cancelada.");
        }

        reserva.setStatus(StatusReserva.CONFIRMADA);
        carroRepository.reservar(carro.getId());
        Reserva reservaSalva = reservaRepository.salvar(reserva);
        notificacaoService.enviarConfirmacao(cliente.getEmail(), reservaSalva.getId());
        return reservaSalva;
    }

    // RN02: valida forma de pagamento e parcelas
    public void validarFormaPagamento(FormaPagamento formaPagamento, int parcelas) {
        if (formaPagamento == FormaPagamento.PIX) {
            if (parcelas != 1) {
                throw new IllegalArgumentException("Pagamento via Pix deve ser a vista (1 parcela).");
            }
        } else if (formaPagamento == FormaPagamento.CARTAO_CREDITO) {
            if (parcelas < 1 || parcelas > 5) {
                throw new IllegalArgumentException(
                        "Cartao de credito aceita de 1 a 5 parcelas. Informado: " + parcelas);
            }
        }
    }

    // RN03: aplica desconto conforme forma de pagamento
    public BigDecimal aplicarDesconto(BigDecimal valorBase, FormaPagamento formaPagamento, int parcelas) {
        if (formaPagamento == FormaPagamento.PIX) {
            return valorBase.multiply(BigDecimal.valueOf(0.90)).setScale(2, RoundingMode.HALF_UP);
        } else if (formaPagamento == FormaPagamento.CARTAO_CREDITO && parcelas == 1) {
            return valorBase.multiply(BigDecimal.valueOf(0.95)).setScale(2, RoundingMode.HALF_UP);
        }
        return valorBase.setScale(2, RoundingMode.HALF_UP);
    }

    // Excecoes de dominio
    public static class CarroIndisponivelException extends RuntimeException {
        public CarroIndisponivelException(String message) { super(message); }
    }

    public static class CnhInvalidaException extends RuntimeException {
        public CnhInvalidaException(String message) { super(message); }
    }

    public static class PagamentoRecusadoException extends RuntimeException {
        public PagamentoRecusadoException(String message) { super(message); }
    }
}
