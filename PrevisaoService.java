package br.com.finanplane.service;

import br.com.finanplane.dao.LancamentoDAO;
import br.com.finanplane.model.TipoLancamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Regra de negócio da previsão de gastos: usa a média dos últimos N meses
 * fechados para projetar receitas, despesas e saldo do próximo mês.
 */
public class PrevisaoService {

    private final LancamentoDAO lancamentoDAO = new LancamentoDAO();

    /** Resultado da previsão. */
    public static class Previsao {
        public final YearMonth mesPrevisto;
        public final BigDecimal receitaPrevista;
        public final BigDecimal despesaPrevista;
        public final BigDecimal saldoPrevisto;
        public final Map<String, BigDecimal> despesaPorCategoria;
        public final int mesesConsiderados;

        Previsao(YearMonth mes, BigDecimal rec, BigDecimal desp, Map<String, BigDecimal> porCat, int meses) {
            this.mesPrevisto = mes;
            this.receitaPrevista = rec;
            this.despesaPrevista = desp;
            this.saldoPrevisto = rec.subtract(desp);
            this.despesaPorCategoria = porCat;
            this.mesesConsiderados = meses;
        }
    }

    /**
     * @param referencia mês atual; a previsão é para o mês seguinte e usa
     *                   como base os {@code meses} meses terminados na referência.
     */
    public Previsao prever(int idUsuario, YearMonth referencia, int meses) throws SQLException {
        LocalDate inicio = referencia.minusMonths(meses - 1L).atDay(1);
        LocalDate fim = referencia.atEndOfMonth();
        BigDecimal divisor = BigDecimal.valueOf(meses);

        BigDecimal receitas = lancamentoDAO.somar(idUsuario, TipoLancamento.RECEITA, inicio, fim);
        BigDecimal despesas = lancamentoDAO.somar(idUsuario, TipoLancamento.DESPESA, inicio, fim);

        Map<String, BigDecimal> porCategoria = new LinkedHashMap<>();
        lancamentoDAO.despesasPorCategoria(idUsuario, inicio, fim)
                .forEach((cat, total) -> porCategoria.put(cat, total.divide(divisor, 2, RoundingMode.HALF_UP)));

        return new Previsao(referencia.plusMonths(1),
                receitas.divide(divisor, 2, RoundingMode.HALF_UP),
                despesas.divide(divisor, 2, RoundingMode.HALF_UP),
                porCategoria, meses);
    }
}
