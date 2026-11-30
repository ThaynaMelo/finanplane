package br.com.finanplane.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Usuario {

    private int id;
    private String nome;
    private String email;
    private String senhaHash;
    private BigDecimal rendaMensal = BigDecimal.ZERO;
    private LocalDateTime dataCadastro;

    public Usuario() {
    }

    public Usuario(String nome, String email, BigDecimal rendaMensal) {
        this.nome = nome;
        this.email = email;
        this.rendaMensal = rendaMensal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }

    public BigDecimal getRendaMensal() { return rendaMensal; }
    public void setRendaMensal(BigDecimal rendaMensal) { this.rendaMensal = rendaMensal; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    @Override
    public String toString() {
        return nome;
    }
}
