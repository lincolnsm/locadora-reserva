package br.ifsp.ads.locadora.infrastructure;

import br.ifsp.ads.locadora.application.ApiPagamento;
import br.ifsp.ads.locadora.domain.FormaPagamento;
import java.math.BigDecimal;

/** Stub da API de Pagamento - aprova qualquer valor positivo. */
public class ApiPagamentoMock implements ApiPagamento {
    @Override
    public boolean processarPagamento(String emailCliente, BigDecimal valor,
                                      FormaPagamento formaPagamento, int parcelas) {
        System.out.println("[API Pagamento] email=" + emailCliente
                + " valor=R$" + valor + " forma=" + formaPagamento + " parcelas=" + parcelas);
        return valor != null && valor.compareTo(BigDecimal.ZERO) > 0;
    }
}
