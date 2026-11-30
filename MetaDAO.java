package br.com.finanplane.dao;

import br.com.finanplane.conexao.Conexao;
import br.com.finanplane.model.Meta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MetaDAO {

    public void inserir(Meta m) throws SQLException {
        String sql = "INSERT INTO meta (id_usuario, titulo, valor_objetivo, valor_atual, data_limite) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, m.getIdUsuario());
            ps.setString(2, m.getTitulo());
            ps.setBigDecimal(3, m.getValorObjetivo());
            ps.setBigDecimal(4, m.getValorAtual());
            setData(ps, 5, m);
            ps.executeUpdate();
        }
    }

    public void atualizar(Meta m) throws SQLException {
        String sql = "UPDATE meta SET titulo = ?, valor_objetivo = ?, valor_atual = ?, data_limite = ? "
                + "WHERE id_meta = ? AND id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getTitulo());
            ps.setBigDecimal(2, m.getValorObjetivo());
            ps.setBigDecimal(3, m.getValorAtual());
            setData(ps, 4, m);
            ps.setInt(5, m.getId());
            ps.setInt(6, m.getIdUsuario());
            ps.executeUpdate();
        }
    }

    public void excluir(int idMeta, int idUsuario) throws SQLException {
        String sql = "DELETE FROM meta WHERE id_meta = ? AND id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMeta);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public List<Meta> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM meta WHERE id_usuario = ? ORDER BY data_limite IS NULL, data_limite";
        List<Meta> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Meta m = new Meta();
                    m.setId(rs.getInt("id_meta"));
                    m.setIdUsuario(rs.getInt("id_usuario"));
                    m.setTitulo(rs.getString("titulo"));
                    m.setValorObjetivo(rs.getBigDecimal("valor_objetivo"));
                    m.setValorAtual(rs.getBigDecimal("valor_atual"));
                    Date d = rs.getDate("data_limite");
                    m.setDataLimite(d != null ? d.toLocalDate() : null);
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    private void setData(PreparedStatement ps, int idx, Meta m) throws SQLException {
        if (m.getDataLimite() != null) {
            ps.setDate(idx, Date.valueOf(m.getDataLimite()));
        } else {
            ps.setNull(idx, Types.DATE);
        }
    }
}
