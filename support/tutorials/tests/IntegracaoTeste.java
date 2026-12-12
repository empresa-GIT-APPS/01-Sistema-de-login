package br.edu.login;

import java.nio.file.Path;

/** Execute apenas contra um banco descartável de teste, em uma porta diferente de 3306. */
public final class IntegracaoTeste {
    public static void main(String[] args) throws Exception {
        int porta = Integer.parseInt(args[0]);
        if (porta == 3306) throw new IllegalArgumentException("Use uma instância de teste isolada.");
        var b = new Banco("jdbc:mysql://127.0.0.1:" + porta + "/dbLogin?connectTimeout=3000", Path.of(args[1]));
        checar(b.pronto(), "Estrutura ausente");
        var contas = new Contas(b);
        String senha = "Uma senha de teste sem dados reais";
        var a = contas.cadastrar("Ana Teste", "ana.teste", "ana@example.invalid", senha.toCharArray());
        contas.cadastrar("Caio Teste", "caio.teste", "caio@example.invalid", senha.toCharArray());
        checar(contas.entrar(" ANA@example.invalid ", senha.toCharArray()).id() == a.id(), "Falha no login por e-mail");
        checar(contas.entrar(" ANA.Teste ", senha.toCharArray()).id() == a.id(), "Falha no login por usuário");
        checar(contas.entrar("ana.teste", "incorreta".toCharArray()) == null, "Senha incorreta foi aceita");
        try {
            contas.cadastrar("Outra", "outra.conta", "ana@example.invalid", senha.toCharArray());
            throw new AssertionError("E-mail duplicado foi aceito");
        } catch (IllegalArgumentException e) { checar(e.getMessage().contains("cadastrado"), "Mensagem de duplicidade"); }
        try {
            contas.cadastrar("Outra", "ANA.TESTE", "outra@example.invalid", senha.toCharArray());
            throw new AssertionError("Usuário duplicado foi aceito");
        } catch (IllegalArgumentException e) { checar(e.getMessage().contains("cadastrado"), "Mensagem de duplicidade"); }
        try (var conn = b.conectar(); var st = conn.createStatement();
             var rs = st.executeQuery("SELECT senha_hash FROM UsuarioLogin WHERE usuario IN ('ana.teste','caio.teste') ORDER BY id")) {
            checar(rs.next(), "Hash ausente"); String primeiro = rs.getString(1);
            checar(!primeiro.contains(senha) && Senha.confere(senha.toCharArray(), primeiro), "Senha não protegida");
            checar(rs.next() && !primeiro.equals(rs.getString(1)), "As contas devem ter salts distintos");
        }
        System.out.println("Cadastro, autenticação, hash com salt e duplicidade passaram.");
    }

    private static void checar(boolean condicao, String erro) { if (!condicao) throw new AssertionError(erro); }
}
