package br.ifsp.ads.locadora.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReservaResponse {
    private Long id;
    private String status;
    private BigDecimal valorTotal;
    private int parcelas;
    private String formaPagamento;
    private String carro;
    private String condutor;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public int getParcelas() { return parcelas; }
    public void setParcelas(int parcelas) { this.parcelas = parcelas; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
    public String getCarro() { return carro; }
    public void setCarro(String carro) { this.carro = carro; }
    public String getCondutor() { return condutor; }
    public void setCondutor(String condutor) { this.condutor = condutor; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
}
