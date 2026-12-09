package br.unitins.tp1.util;

public final class CpfUtil {
    private CpfUtil() {}

    public static String normalizarOpcional(String cpf) {
        if (cpf == null || cpf.isBlank()) return null;
        if (!cpf.matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}")) {
            throw new jakarta.ws.rs.BadRequestException("CPF invalido.");
        }
        String normalizado = cpf.replaceAll("[^0-9]", "");
        if (!valido(normalizado)) throw new jakarta.ws.rs.BadRequestException("CPF invalido.");
        return normalizado;
    }

    public static boolean valido(String cpf) {
        if (cpf == null || !cpf.matches("[0-9]{11}") || cpf.chars().distinct().count() == 1) return false;
        for (int n = 9; n <= 10; n++) {
            int soma = 0;
            for (int i = 0; i < n; i++) soma += (cpf.charAt(i) - '0') * (n + 1 - i);
            int digito = (soma * 10) % 11;
            if (digito == 10) digito = 0;
            if (cpf.charAt(n) - '0' != digito) return false;
        }
        return true;
    }
}
