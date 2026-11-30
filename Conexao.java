package br.com.finanplane.conexao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Responsável por abrir conexões JDBC com o banco MySQL "finanplane".
 * Os dados de acesso ficam em src/main/resources/db.properties.
 */
public final class Conexao {

    private static final String ARQUIVO_CONFIG = "/db.properties";
    private static String url;
    private static String usuario;
    private static String senha;

    private Conexao() {
    }

    private static synchronized void carregarConfiguracao() {
        if (url != null) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Conexao.class.getResourceAsStream(ARQUIVO_CONFIG)) {
            if (in == null) {
                throw new IllegalStateException("Arquivo db.properties não encontrado.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler db.properties: " + e.getMessage(), e);
        }
        url = props.getProperty("db.url");
        usuario = props.getProperty("db.usuario");
        senha = props.getProperty("db.senha");
    }

    /** Abre uma nova conexão. Deve ser fechada com try-with-resources. */
    public static Connection getConexao() throws SQLException {
        carregarConfiguracao();
        return DriverManager.getConnection(url, usuario, senha);
    }

    /** Testa se o banco está acessível. */
    public static boolean testar() {
        try (Connection c = getConexao()) {
            return c.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }
}
