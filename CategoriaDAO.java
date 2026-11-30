package br.com.finanplane.dao;

import br.com.finanplane.conexao.Conexao;
import br.com.finanplane.model.Categoria;
import br.com.finanplane.model.TipoLancamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public void inserir(Categoria cat) throws SQLException {
        String sql = "INSERT INTO categoria (id_usuario, nome, tipo, descricao) VALUES (?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cat.getIdUsuario());
            ps.setString(2, cat.getNome());
            ps.setString(3, cat.getTipo().name());
            ps.setString(4, cat.getDescricao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cat.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Categoria cat) throws SQLException {
        String sql = "UPDATE categoria SET nome = ?, tipo = ?, descricao = ? "
                + "WHERE id_categoria = ? AND id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cat.getNome());
            ps.setString(2, cat.getTipo().name());
            ps.setString(3, cat.getDescricao());
            ps.setInt(4, cat.getId());
            ps.setInt(5, cat.getIdUsuario());
            ps.executeUpdate();
        }
    }

    /**
     * Exclui a categoria. O banco impede a exclusão se houver lançamentos
     * vinculados (FK ON DELETE RESTRICT) - nesse caso lança SQLException.
     */
    public void excluir(int idCategoria, int idUsuario) throws SQLException {
        String sql = "DELETE FROM categoria WHERE id_categoria = ? AND id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public int contarLancamentos(int idCategoria) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lancamento WHERE id_categoria = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<Categoria> listarPorUsuario(int idUsuario) throws SQLException {
        return listar(idUsuario, null);
    }

    public List<Categoria> listarPorTipo(int idUsuario, TipoLancamento tipo) throws SQLException {
        return listar(idUsuario, tipo);
    }

    private List<Categoria> listar(int idUsuario, TipoLancamento tipo) throws SQLException {
        String sql = "SELECT * FROM categoria WHERE id_usuario = ?"
                + (tipo != null ? " AND tipo = ?" : "")
                + " ORDER BY tipo DESC, nome";
        List<Categoria> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            if (tipo != null) {
                ps.setString(2, tipo.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    static Categoria mapear(ResultSet rs) throws SQLException {
        Categoria cat = new Categoria();
        cat.setId(rs.getInt("id_categoria"));
        cat.setIdUsuario(rs.getInt("id_usuario"));
        cat.setNome(rs.getString("nome"));
        cat.setTipo(TipoLancamento.valueOf(rs.getString("tipo")));
        cat.setDescricao(rs.getString("descricao"));
        return cat;
    }
}
