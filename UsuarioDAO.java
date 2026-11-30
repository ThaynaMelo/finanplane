package br.com.finanplane.dao;

import br.com.finanplane.conexao.Conexao;
import br.com.finanplane.model.Usuario;
import br.com.finanplane.util.Seguranca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class UsuarioDAO {

    /** Cadastra o usuário, gravando a senha como hash SHA-256. */
    public void inserir(Usuario u, String senhaPura) throws SQLException {
        String sql = "INSERT INTO usuario (nome, email, senha_hash, renda_mensal) VALUES (?, ?, ?, ?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail().trim().toLowerCase());
            ps.setString(3, Seguranca.hashSha256(senhaPura));
            ps.setBigDecimal(4, u.getRendaMensal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getInt(1));
                }
            }
        }
    }

    public void atualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, email = ?, renda_mensal = ? WHERE id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getEmail().trim().toLowerCase());
            ps.setBigDecimal(3, u.getRendaMensal());
            ps.setInt(4, u.getId());
            ps.executeUpdate();
        }
    }

    public void alterarSenha(int idUsuario, String novaSenha) throws SQLException {
        String sql = "UPDATE usuario SET senha_hash = ? WHERE id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, Seguranca.hashSha256(novaSenha));
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Retorna o usuário se e-mail e senha conferirem; caso contrário, null. */
    public Usuario autenticar(String email, String senhaPura) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE email = ? AND senha_hash = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, Seguranca.hashSha256(senhaPura));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean emailExiste(String email) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE email = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id_usuario = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setRendaMensal(rs.getBigDecimal("renda_mensal"));
        Timestamp ts = rs.getTimestamp("data_cadastro");
        if (ts != null) {
            u.setDataCadastro(ts.toLocalDateTime());
        }
        return u;
    }
}
