package br.unitins.tp1.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import br.unitins.tp1.model.Usuario;

public final class TokenRecuperacaoUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private TokenRecuperacaoUtil() {}

    public static String gerar() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String hash(String valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }

    // Invalida o token se email, senha, perfil ou vinculo mudarem apos a emissao.
    public static String estado(Usuario u) {
        return hash(u.getEmail() + "\n" + u.getSenha() + "\n" + u.getPerfil()
                + "\n" + u.getKeycloakId());
    }
}
