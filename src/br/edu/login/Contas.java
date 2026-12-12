package br.edu.login;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Locale;

final class Contas {
    record Usuario(long id, String nome) {}
    private final Banco banco;
    Contas(Banco banco) { this.banco = banco; }

    Usuario entrar(String identificador, char[] senha) throws SQLException {
        try {
            if (senha.length == 0 || senha.length > 128) return null;
            boolean porEmail = identificador.contains("@");
            String valor = porEmail ? email(identificador) : normalizarUsuario(identificador);
            String sql = porEmail ? "SELECT id,nome,senha_hash FROM UsuarioLogin WHERE email=?"
                                  : "SELECT id,nome,senha_hash FROM UsuarioLogin WHERE usuario=?";
            try (var c = banco.conectar(); var p = c.prepareStatement(sql)) {
                p.setString(1, valor);
                try (var r = p.executeQuery()) {
                    return r.next() && Senha.confere(senha, r.getString("senha_hash"))
                            ? new Usuario(r.getLong("id"),r.getString("nome")) : null;
                }
            }
        } finally { Arrays.fill(senha, '\0'); }
    }

    Usuario cadastrar(String nome, String usuario, String email, char[] senha) throws SQLException {
        try {
            nome = nome.strip();
            if (nome.isEmpty() || nome.length() > 100) throw new IllegalArgumentException("Informe um nome de até 100 caracteres.");
            usuario = normalizarUsuario(usuario);
            email = email(email);
            if (senha.length < 8 || senha.length > 128) throw new IllegalArgumentException("Use uma senha de 8 a 128 caracteres.");
            try (var c = banco.conectar(); var p = c.prepareStatement("INSERT INTO UsuarioLogin(nome,usuario,email,senha_hash) VALUES (?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                p.setString(1, nome); p.setString(2, usuario); p.setString(3, email); p.setString(4, Senha.armazenar(senha));
                p.executeUpdate();
                try (var r = p.getGeneratedKeys()) {
                    if (!r.next()) throw new SQLException("Conta criada sem ID retornado.");
                    return new Usuario(r.getLong(1), nome);
                }
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) throw new IllegalArgumentException("Esse usuário ou e-mail já está cadastrado.");
                throw e;
            }
        } finally { Arrays.fill(senha, '\0'); }
    }

    private static String normalizarUsuario(String valor) {
        String usuario = valor.strip().toLowerCase(Locale.ROOT);
        if (!usuario.matches("[a-z0-9][a-z0-9._-]{2,31}")) {
            throw new IllegalArgumentException("Use de 3 a 32 caracteres no usuário: letras sem acento, números, ponto, hífen ou sublinhado. Comece com uma letra ou número.");
        }
        return usuario;
    }

    private static String email(String valor) {
        String email = valor.strip().toLowerCase(Locale.ROOT);
        if (email.length() > 254 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Informe um e-mail válido.");
        return email;
    }
}
