package br.edu.login;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Senha {
    private static final int ITERACOES = 600_000;
    private static final String FORMATO = "pbkdf2-sha256";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    static String armazenar(char[] senha) {
        var salt = new byte[16];
        ALEATORIO.nextBytes(salt);
        var enc = Base64.getEncoder();
        return FORMATO + ":" + ITERACOES + ":" + enc.encodeToString(salt) + ":" + enc.encodeToString(derivar(senha, salt, ITERACOES));
    }

    static boolean confere(char[] senha, String armazenada) {
        try {
            var partes = armazenada.split(":", -1);
            if (partes.length != 4 || !FORMATO.equals(partes[0])) return false;
            var dec = Base64.getDecoder();
            byte[] salt = dec.decode(partes[2]);
            byte[] chave = dec.decode(partes[3]);
            int iteracoes = Integer.parseInt(partes[1]);
            if (salt.length != 16 || chave.length != 32 || iteracoes < 100_000 || iteracoes > 2_000_000) return false;
            return MessageDigest.isEqual(chave, derivar(senha, salt, iteracoes));
        } catch (IllegalArgumentException e) { return false; }
    }

    private static byte[] derivar(char[] senha, byte[] salt, int iteracoes) {
        var spec = new PBEKeySpec(senha, salt, iteracoes, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException("Não foi possível proteger a senha.", e); }
        finally { spec.clearPassword(); }
    }
}
