package br.ifsp.ads.locadora.application;

import br.ifsp.ads.locadora.domain.Reserva;

public interface ReservaRepository {
    Reserva salvar(Reserva reserva);
}
