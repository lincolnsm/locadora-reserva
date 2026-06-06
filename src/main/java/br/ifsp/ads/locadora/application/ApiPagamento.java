package br.ifsp.ads.locadora.application;

import br.ifsp.ads.locadora.domain.FormaPagamento;
import java.math.BigDecimal;

public interface ApiPagamento {
    boolean processarPagamento(String emailCliente, BigDecimal valor,
                               FormaPagamento formaPagamento, int parcelas);
}
