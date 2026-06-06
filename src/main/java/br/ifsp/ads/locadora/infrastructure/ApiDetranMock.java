package br.ifsp.ads.locadora.infrastructure;

import br.ifsp.ads.locadora.application.ApiDetran;
import java.util.Set;

/** Stub da API Detran - CNHs cadastradas sao consideradas validas. */
public class ApiDetranMock implements ApiDetran {
    private final Set<String> cnhsValidas = Set.of("00001111222", "33334444555", "99998888777");

    @Override
    public boolean validarCnh(String numeroCnh) {
        return cnhsValidas.contains(numeroCnh);
    }
}
