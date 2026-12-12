package br.edu.login;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Banco {
    private static final String URL_PADRAO = "jdbc:mysql://localhost:3306/dbLogin"
            + "?allowPublicKeyRetrieval=true&serverTimezone=UTC&connectTimeout=3000&socketTimeout=5000";
    private final String url;
    private final Path arquivo;

    public Banco() {
        this(URL_PADRAO, Path.of(System.getProperty("user.home"), ".config", "prosacode", "login.properties"));
    }

    Banco(String url, Path arquivo) {
        this.url = url;
        this.arquivo = arquivo;
    }

    public Connection conectar() throws SQLException {
        var config = new Properties();
        try (var stream = Files.newInputStream(arquivo)) {
            config.load(stream);
        } catch (IOException e) {
            throw new SQLException("A configuração local do login ainda não existe.", e);
        }
        return DriverManager.getConnection(url, config.getProperty("user"), config.getProperty("password"));
    }

    boolean pronto() {
        try (var conn = conectar(); var stmt = conn.createStatement()) {
            try (var r = stmt.executeQuery("SELECT id, usuario, senha_hash FROM UsuarioLogin WHERE 1=0")) {}
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}
