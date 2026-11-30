package br.com.finanplane.dao;

import br.com.finanplane.conexao.Conexao;
import br.com.finanplane.model.Categoria;
import br.com.finanplane.model.Lancamento;
import br.com.finanplane.model.TipoLancamento;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LancamentoDAO {

    private static final String SELECT_BASE =
            "SELECT l.*, c.id_categoria, c.id_usuario AS cat_usuario, c.nome, c.tipo AS cat_tipo, c.descricao AS cat_descricao "
            + "FROM lancamento l INNER JOIN categoria c ON c.id_categoria = l.id_categoria ";

    public void inserir(Lancamento l) throws SQLException {
        String sql = "INSERT INTO lancamento (id_usuario, id_categoria, descricao, valor, data_lancamento, "
                + "tipo, forma_pagamento, observacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, l);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    l.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Lancamento l) throws SQLException {
        String sql = "UPDATE lancamento SET id_usuario = ?, id_categoria = ?, descricao = ?, valor = ?, "
                + "data_lancamento = ?, tipo = ?, forma_pagamento = ?, observacao = ? "
                + "WHERE id_lancamento = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, l);
            ps.setInt(9, l.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int idLancamento, int idUsuario) throws SQLException {
        String sql = "DELETE FROM lancamento WHERE id_lancamento = ? AND id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idLancamento);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /**
     * Consulta com filtros opcionais (null = sem filtro).
     */
    public List<Lancamento> consultar(int idUsuario, LocalDate inicio, LocalDate fim,
                                      TipoLancamento tipo, Integer idCategoria, String texto) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE l.id_usuario = ?");
        List<Object> params = new ArrayList<>();
        params.add(idUsuario);
        if (inicio != null) {
            sql.append(" AND l.data_lancamento >= ?");
            params.add(Date.valueOf(inicio));
        }
        if (fim != null) {
            sql.append(" AND l.data_lancamento <= ?");
            params.add(Date.valueOf(fim));
        }
        if (tipo != null) {
            sql.append(" AND l.tipo = ?");
            params.add(tipo.name());
        }
        if (idCategoria != null) {
            sql.append(" AND l.id_categoria = ?");
            params.add(idCategoria);
        }
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND l.descricao LIKE ?");
            params.add("%" + texto.trim() + "%");
        }
        sql.append(" ORDER BY l.data_lancamento DESC, l.id_lancamento DESC");

        List<Lancamento> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Lancamento> listarRecentes(int idUsuario, int quantidade) throws SQLException {
        String sql = SELECT_BASE + "WHERE l.id_usuario = ? ORDER BY l.data_lancamento DESC, l.id_lancamento DESC LIMIT ?";
        List<Lancamento> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, quantidade);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Soma de receitas ou despesas do usuário em um período. */
    public BigDecimal somar(int idUsuario, TipoLancamento tipo, LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT COALESCE(SUM(valor), 0) FROM lancamento "
                + "WHERE id_usuario = ? AND tipo = ? AND data_lancamento BETWEEN ? AND ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, tipo.name());
            ps.setDate(3, Date.valueOf(inicio));
            ps.setDate(4, Date.valueOf(fim));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    /** Saldo acumulado de todos os lançamentos do usuário. */
    public BigDecimal saldoGeral(int idUsuario) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN tipo = 'RECEITA' THEN valor ELSE -valor END), 0) "
                + "FROM lancamento WHERE id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    /** Total de despesas por categoria no período (para relatório). */
    public Map<String, BigDecimal> despesasPorCategoria(int idUsuario, LocalDate inicio, LocalDate fim) throws SQLException {
        String sql = "SELECT c.nome, SUM(l.valor) AS total FROM lancamento l "
                + "INNER JOIN categoria c ON c.id_categoria = l.id_categoria "
                + "WHERE l.id_usuario = ? AND l.tipo = 'DESPESA' AND l.data_lancamento BETWEEN ? AND ? "
                + "GROUP BY c.nome ORDER BY total DESC";
        Map<String, BigDecimal> mapa = new LinkedHashMap<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(inicio));
            ps.setDate(3, Date.valueOf(fim));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getString("nome"), rs.getBigDecimal("total"));
                }
            }
        }
        return mapa;
    }

    /** Total gasto em uma categoria num mês/ano. */
    public BigDecimal gastoCategoriaMes(int idUsuario, int idCategoria, int mes, int ano) throws SQLException {
        String sql = "SELECT COALESCE(SUM(valor), 0) FROM lancamento WHERE id_usuario = ? AND id_categoria = ? "
                + "AND tipo = 'DESPESA' AND MONTH(data_lancamento) = ? AND YEAR(data_lancamento) = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idCategoria);
            ps.setInt(3, mes);
            ps.setInt(4, ano);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private void preencher(PreparedStatement ps, Lancamento l) throws SQLException {
        ps.setInt(1, l.getIdUsuario());
        ps.setInt(2, l.getCategoria().getId());
        ps.setString(3, l.getDescricao());
        ps.setBigDecimal(4, l.getValor());
        ps.setDate(5, Date.valueOf(l.getData()));
        ps.setString(6, l.getTipo().name());
        ps.setString(7, l.getFormaPagamento());
        ps.setString(8, l.getObservacao());
    }

    private Lancamento mapear(ResultSet rs) throws SQLException {
        Categoria cat = new Categoria();
        cat.setId(rs.getInt("id_categoria"));
        cat.setIdUsuario(rs.getInt("cat_usuario"));
        cat.setNome(rs.getString("nome"));
        cat.setTipo(TipoLancamento.valueOf(rs.getString("cat_tipo")));
        cat.setDescricao(rs.getString("cat_descricao"));

        Lancamento l = new Lancamento();
        l.setId(rs.getInt("id_lancamento"));
        l.setIdUsuario(rs.getInt("id_usuario"));
        l.setCategoria(cat);
        l.setDescricao(rs.getString("descricao"));
        l.setValor(rs.getBigDecimal("valor"));
        l.setData(rs.getDate("data_lancamento").toLocalDate());
        l.setTipo(TipoLancamento.valueOf(rs.getString("tipo")));
        l.setFormaPagamento(rs.getString("forma_pagamento"));
        l.setObservacao(rs.getString("observacao"));
        return l;
    }
}
