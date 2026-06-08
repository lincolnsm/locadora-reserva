package br.ifsp.ads.locadora.controller;

import br.ifsp.ads.locadora.application.CarroRepository;
import br.ifsp.ads.locadora.application.ReservarCarroUseCase;
import br.ifsp.ads.locadora.controller.dto.ReservaRequest;
import br.ifsp.ads.locadora.controller.dto.ReservaResponse;
import br.ifsp.ads.locadora.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReservaController {

    private final ReservarCarroUseCase useCase;
    private final CarroRepository carroRepository;

    public ReservaController(ReservarCarroUseCase useCase, CarroRepository carroRepository) {
        this.useCase = useCase;
        this.carroRepository = carroRepository;
    }

    @GetMapping("/carros")
    public ResponseEntity<?> listarCarros() {
        return ResponseEntity.ok(carroRepository.listarTodos());
    }

    @PostMapping("/reservas")
    public ResponseEntity<?> reservar(@RequestBody ReservaRequest req) {
        Carro carro = useCase.verificarDisponibilidade(
                req.getModelo(), req.getDataInicio(), req.getDataFim());

        Condutor condutor = new Condutor(null,
                req.getCondutorNome(), req.getCondutorCpf(),
                req.getCondutorCnh(), req.getCondutorValidadeCnh());

        BigDecimal valorBase = useCase.validarCondutorECalcularValor(
                condutor, carro, req.getDataInicio(), req.getDataFim());

        FormaPagamento formaPagamento = FormaPagamento.valueOf(req.getFormaPagamento());

        // Cliente fixo do mock
        Cliente cliente = new Cliente(1L, "Joao da Silva", "111.222.333-44", "joao@email.com");

        Reserva reserva = useCase.confirmarReserva(
                cliente, carro, condutor,
                req.getDataInicio(), req.getDataFim(),
                formaPagamento, req.getParcelas(), valorBase);

        return ResponseEntity.ok(toResponse(reserva));
    }

    @ExceptionHandler(ReservarCarroUseCase.CarroIndisponivelException.class)
    public ResponseEntity<?> handleCarroIndisponivel(ReservarCarroUseCase.CarroIndisponivelException e) {
        return ResponseEntity.status(409).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(ReservarCarroUseCase.CnhInvalidaException.class)
    public ResponseEntity<?> handleCnhInvalida(ReservarCarroUseCase.CnhInvalidaException e) {
        return ResponseEntity.status(422).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(ReservarCarroUseCase.PagamentoRecusadoException.class)
    public ResponseEntity<?> handlePagamentoRecusado(ReservarCarroUseCase.PagamentoRecusadoException e) {
        return ResponseEntity.status(402).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(400).body(Map.of("erro", e.getMessage()));
    }

    private ReservaResponse toResponse(Reserva r) {
        ReservaResponse resp = new ReservaResponse();
        resp.setId(r.getId());
        resp.setStatus(r.getStatus().name());
        resp.setValorTotal(r.getValorTotal());
        resp.setParcelas(r.getParcelas());
        resp.setFormaPagamento(r.getFormaPagamento().name());
        resp.setCarro(r.getCarro().getModelo());
        resp.setCondutor(r.getCondutor().getNome());
        resp.setDataInicio(r.getDataInicio());
        resp.setDataFim(r.getDataFim());
        return resp;
    }
}
