package br.ifsp.ads.locadora.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Reserva {
    private Long id;
    private Cliente cliente;
    private Carro carro;
    private Condutor condutor;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private FormaPagamento formaPagamento;
    private int parcelas;
    private BigDecimal valorTotal;
    private StatusReserva status;

    public Reserva(Long id, Cliente cliente, Carro carro, Condutor condutor,
                   LocalDate dataInicio, LocalDate dataFim) {
        this.id = id; this.cliente = cliente; this.carro = carro;
        this.condutor = condutor; this.dataInicio = dataInicio; this.dataFim = dataFim;
        this.status = StatusReserva.PENDENTE;
        this.parcelas = 1;
    }
    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Carro getCarro() { return carro; }
    public Condutor getCondutor() { return condutor; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento f) { this.formaPagamento = f; }
    public int getParcelas() { return parcelas; }
    public void setParcelas(int p) { this.parcelas = p; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal v) { this.valorTotal = v; }
    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva s) { this.status = s; }

    public long getNumeroDias() {
        return dataInicio.until(dataFim).getDays();
    }

    @Override
    public String toString() {
        return "Reserva{id=" + id
                + ", cliente=" + cliente.getNome()
                + ", carro=" + carro.getModelo()
                + ", condutor=" + condutor.getNome()
                + ", periodo=" + dataInicio + " a " + dataFim
                + ", formaPagamento=" + formaPagamento
                + ", parcelas=" + parcelas
                + ", valorTotal=" + valorTotal
                + ", status=" + status + "}";
    }
}
