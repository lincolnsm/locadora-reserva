package br.ifsp.ads.locadora.infrastructure;

import br.ifsp.ads.locadora.application.CarroRepository;
import br.ifsp.ads.locadora.domain.Carro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class CarroRepositoryMock implements CarroRepository {
    private final Map<Long, Carro> carros = new HashMap<>();
    private final Set<Long> carrosReservados = new HashSet<>();

    public CarroRepositoryMock() {
        carros.put(1L, new Carro(1L, "Toyota Corolla",    "ABC-1234", new BigDecimal("150.00"), true));
        carros.put(2L, new Carro(2L, "Honda Civic",       "DEF-5678", new BigDecimal("130.00"), true));
        carros.put(3L, new Carro(3L, "Volkswagen Polo",   "GHI-9012", new BigDecimal("100.00"), false));
    }

    @Override
    public Optional<Carro> buscarPorModelo(String modelo) {
        return carros.values().stream()
                .filter(c -> c.getModelo().equalsIgnoreCase(modelo))
                .findFirst();
    }

    @Override
    public boolean verificarDisponibilidade(Long carroId, LocalDate dataInicio, LocalDate dataFim) {
        Carro carro = carros.get(carroId);
        return carro != null && carro.isDisponivel() && !carrosReservados.contains(carroId);
    }

    @Override
    public void reservar(Long carroId) {
        carrosReservados.add(carroId);
        Carro carro = carros.get(carroId);
        if (carro != null) carro.setDisponivel(false);
    }

    public Collection<Carro> listarTodos() { return carros.values(); }
}
