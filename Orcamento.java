package br.com.finanplane.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Limite mensal de gasto para uma categoria de despesa. */
public class Orcamento {

    private int id;
    private int idUsuario;
    private Categoria categoria;
    private int mes;
    private int ano;
    private BigDecimal valorLimite;
    /** Preenchido nas consultas: total gasto na categoria no mês. */
    private BigDecimal valorGasto = BigDecimal.ZERO;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public int getMes() { return mes; }
    public void setMes(int mes) { this.mes = mes; }

    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }

    public BigDecimal getValorLimite() { return valorLimite; }
    public void setValorLimite(BigDecimal valorLimite) { this.valorLimite = valorLimite; }

    public BigDecimal getValorGasto() { return valorGasto; }
    public void setValorGasto(BigDecimal valorGasto) { this.valorGasto = valorGasto; }

    public BigDecimal getSaldo() {
        return valorLimite.subtract(valorGasto);
    }

    /** Percentual do limite já utilizado (0 a 100+). */
    public int getPercentualUsado() {
        if (valorLimite == null || valorLimite.signum() == 0) {
            return 0;
        }
        return valorGasto.multiply(BigDecimal.valueOf(100))
                .divide(valorLimite, 0, RoundingMode.HALF_UP).intValue();
    }

    public boolean isEstourado() {
        return valorGasto.compareTo(valorLimite) > 0;
    }
}
