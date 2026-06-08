package br.ifsp.ads.locadora.controller.dto;

import java.time.LocalDate;

public class ReservaRequest {
    private String modelo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String condutorNome;
    private String condutorCpf;
    private String condutorCnh;
    private LocalDate condutorValidadeCnh;
    private String formaPagamento;
    private int parcelas;

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public String getCondutorNome() { return condutorNome; }
    public void setCondutorNome(String condutorNome) { this.condutorNome = condutorNome; }
    public String getCondutorCpf() { return condutorCpf; }
    public void setCondutorCpf(String condutorCpf) { this.condutorCpf = condutorCpf; }
    public String getCondutorCnh() { return condutorCnh; }
    public void setCondutorCnh(String condutorCnh) { this.condutorCnh = condutorCnh; }
    public LocalDate getCondutorValidadeCnh() { return condutorValidadeCnh; }
    public void setCondutorValidadeCnh(LocalDate condutorValidadeCnh) { this.condutorValidadeCnh = condutorValidadeCnh; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
    public int getParcelas() { return parcelas; }
    public void setParcelas(int parcelas) { this.parcelas = parcelas; }
}
