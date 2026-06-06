package br.ifsp.ads.locadora.domain;

import java.time.LocalDate;

public class Condutor {
    private Long id;
    private String nome;
    private String cpf;
    private String numeroCnh;
    private LocalDate validadeCnh;

    public Condutor(Long id, String nome, String cpf, String numeroCnh, LocalDate validadeCnh) {
        this.id = id; this.nome = nome; this.cpf = cpf;
        this.numeroCnh = numeroCnh; this.validadeCnh = validadeCnh;
    }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getNumeroCnh() { return numeroCnh; }
    public LocalDate getValidadeCnh() { return validadeCnh; }

    public boolean isCnhValida() {
        return validadeCnh != null && validadeCnh.isAfter(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Condutor{id=" + id + ", nome='" + nome + "', cnh='" + numeroCnh
                + "', validadeCnh=" + validadeCnh + ", cnhValida=" + isCnhValida() + "}";
    }
}
