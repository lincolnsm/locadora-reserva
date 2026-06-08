package br.ifsp.ads.locadora.config;

import br.ifsp.ads.locadora.application.*;
import br.ifsp.ads.locadora.infrastructure.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public CarroRepository carroRepository() {
        return new CarroRepositoryMock();
    }

    @Bean
    public ReservaRepository reservaRepository() {
        return new ReservaRepositoryMock();
    }

    @Bean
    public ApiDetran apiDetran() {
        return new ApiDetranMock();
    }

    @Bean
    public ApiPagamento apiPagamento() {
        return new ApiPagamentoMock();
    }

    @Bean
    public NotificacaoService notificacaoService() {
        return new NotificacaoServiceMock();
    }

    @Bean
    public ReservarCarroUseCase reservarCarroUseCase(
            CarroRepository carroRepository,
            ReservaRepository reservaRepository,
            ApiDetran apiDetran,
            ApiPagamento apiPagamento,
            NotificacaoService notificacaoService) {
        return new ReservarCarroUseCase(
                carroRepository, reservaRepository, apiDetran, apiPagamento, notificacaoService);
    }
}
