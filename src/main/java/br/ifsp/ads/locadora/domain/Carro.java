package br.ifsp.ads.locadora.domain;

import java.math.BigDecimal;

public class Carro {
    private Long id;
    private String modelo;
    private String placa;
    private BigDecimal valorDiaria;
    private boolean disponivel;

    public Carro(Long id, String modelo, String placa, BigDecimal valorDiaria, boolean disponivel) {
        this.id = id; this.modelo = modelo; this.placa = placa;
        this.valorDiaria = valorDiaria; this.disponivel = disponivel;
    }
    public Long getId() { return id; }
    public String getModelo() { return modelo; }
    public String getPlaca() { return placa; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    @Override
    public String toString() {
        return "Carro{id=" + id + ", modelo='" + modelo + "', placa='" + placa
                + "', valorDiaria=" + valorDiaria + ", disponivel=" + disponivel + "}";
    }
}
