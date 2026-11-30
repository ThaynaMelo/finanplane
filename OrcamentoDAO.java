package br.com.finanplane.dao;

import br.com.finanplane.conexao.Conexao;
import br.com.finanplane.model.Orcamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrcamentoDAO {

    /**
     * Grava o orçamento. Se já existir para a mesma categoria/mês/ano,
     * atualiza o valor limite (INSERT ... ON DUPLICATE KEY UPDATE).
     */
    public void salvar(Orcamento o) throws SQLException {
        String sql = "INSERT INTO orcamento (id_usuario, id_categoria, mes, ano, valor_limite) "
                + "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE valor_limite = VALUES(valor_limite)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, o.getIdUsuario());
            ps.setInt(2, o.getCategoria().getId());
            ps.setInt(3, o.getMes());
            ps.setInt(4, o.getAno());
            ps.setBigDecimal(5, o.getValorLimite());
            ps.executeUpdate();
        }
    }

    public void excluir(int idOrcamento, int idUsuario) throws SQLException {
        String sql = "DELETE FROM orcamento WHERE id_orcamento = ? AND id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idOrcamento);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Orçamentos do mês, já com o valor gasto calculado em cada categoria. */
    public List<Orcamento> listarPorMes(int idUsuario, int mes, int ano) throws SQLException {
        String sql = "SELECT o.*, c.id_categoria, c.id_usuario, c.nome, c.tipo, c.descricao, "
                + "  (SELECT COALESCE(SUM(l.valor), 0) FROM lancamento l "
                + "    WHERE l.id_usuario = o.id_usuario AND l.id_categoria = o.id_categoria "
                + "      AND l.tipo = 'DESPESA' AND MONTH(l.data_lancamento) = o.mes "
                + "      AND YEAR(l.data_lancamento) = o.ano) AS gasto "
                + "FROM orcamento o INNER JOIN categoria c ON c.id_categoria = o.id_categoria "
                + "WHERE o.id_usuario = ? AND o.mes = ? AND o.ano = ? ORDER BY c.nome";
        List<Orcamento> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, mes);
            ps.setInt(3, ano);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Orcamento o = new Orcamento();
                    o.setId(rs.getInt("id_orcamento"));
                    o.setIdUsuario(rs.getInt("id_usuario"));
                    o.setMes(rs.getInt("mes"));
                    o.setAno(rs.getInt("ano"));
                    o.setValorLimite(rs.getBigDecimal("valor_limite"));
                    o.setValorGasto(rs.getBigDecimal("gasto"));
                    o.setCategoria(CategoriaDAO.mapear(rs));
                    lista.add(o);
                }
            }
        }
        return lista;
    }
}
