package br.com.finanplane.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Objetivo de economia do usuário. */
public class Meta {

    private int id;
    private int idUsuario;
    private String titulo;
    private BigDecimal valorObjetivo;
    private BigDecimal valorAtual = BigDecimal.ZERO;
    private LocalDate dataLimite;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public BigDecimal getValorObjetivo() { return valorObjetivo; }
    public void setValorObjetivo(BigDecimal valorObjetivo) { this.valorObjetivo = valorObjetivo; }

    public BigDecimal getValorAtual() { return valorAtual; }
    public void setValorAtual(BigDecimal valorAtual) { this.valorAtual = valorAtual; }

    public LocalDate getDataLimite() { return dataLimite; }
    public void setDataLimite(LocalDate dataLimite) { this.dataLimite = dataLimite; }

    public int getPercentualConcluido() {
        if (valorObjetivo == null || valorObjetivo.signum() == 0) {
            return 0;
        }
        return valorAtual.multiply(BigDecimal.valueOf(100))
                .divide(valorObjetivo, 0, RoundingMode.HALF_UP).intValue();
    }
}
