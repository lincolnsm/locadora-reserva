package br.ifsp.ads.locadora.infrastructure;

import br.ifsp.ads.locadora.application.ReservaRepository;
import br.ifsp.ads.locadora.domain.Reserva;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class ReservaRepositoryMock implements ReservaRepository {
    private final List<Reserva> reservas = new ArrayList<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    @Override
    public Reserva salvar(Reserva reserva) {
        Reserva comId = new Reserva(
                sequencia.getAndIncrement(),
                reserva.getCliente(), reserva.getCarro(), reserva.getCondutor(),
                reserva.getDataInicio(), reserva.getDataFim());
        comId.setFormaPagamento(reserva.getFormaPagamento());
        comId.setParcelas(reserva.getParcelas());
        comId.setValorTotal(reserva.getValorTotal());
        comId.setStatus(reserva.getStatus());
        reservas.add(comId);
        return comId;
    }

    public List<Reserva> listarTodas() { return new ArrayList<>(reservas); }
}
