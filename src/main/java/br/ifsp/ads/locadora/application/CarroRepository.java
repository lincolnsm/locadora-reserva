package br.ifsp.ads.locadora.application;

import br.ifsp.ads.locadora.domain.Carro;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

public interface CarroRepository {
    Optional<Carro> buscarPorModelo(String modelo);
    boolean verificarDisponibilidade(Long carroId, LocalDate dataInicio, LocalDate dataFim);
    void reservar(Long carroId);
    Collection<Carro> listarTodos();
}
