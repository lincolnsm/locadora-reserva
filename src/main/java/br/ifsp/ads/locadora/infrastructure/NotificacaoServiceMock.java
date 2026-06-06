package br.ifsp.ads.locadora.infrastructure;

import br.ifsp.ads.locadora.application.NotificacaoService;

/** Stub do servico de e-mail. */
public class NotificacaoServiceMock implements NotificacaoService {
    @Override
    public void enviarConfirmacao(String email, Long reservaId) {
        System.out.println("[Notificacao] Link enviado para: " + email + " | Reserva #" + reservaId);
    }
}
