package br.unitins.tp1.util;

import br.unitins.tp1.model.Cliente;
import java.time.LocalDate;

public final class CadastroUtil {
    private CadastroUtil() {}
    public static boolean completo(Cliente cliente) {
        return CpfUtil.valido(cliente.getCpf())
                && cliente.getTelefone() != null && cliente.getTelefone().matches("[0-9]{10,11}")
                && cliente.getDataNascimento() != null && cliente.getDataNascimento().isBefore(LocalDate.now())
                && cliente.getEnderecos() != null && !cliente.getEnderecos().isEmpty();
    }
}
