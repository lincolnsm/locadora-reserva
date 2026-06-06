package br.ifsp.ads.locadora.application;

public interface NotificacaoService {
    void enviarConfirmacao(String email, Long reservaId);
}
