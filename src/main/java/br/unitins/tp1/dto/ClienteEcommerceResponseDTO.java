package br.unitins.tp1.dto;

import java.time.LocalDate;
import br.unitins.tp1.model.Cliente;

/** Dados da propria conta para cadastro e perfil, sem metadados administrativos. */
public record ClienteEcommerceResponseDTO(
        Long id, String nome, String email, String cpf, String telefone,
        LocalDate dataNascimento, Boolean cadastroCompleto, long version) {
    public static ClienteEcommerceResponseDTO fromEntity(Cliente c) {
        return new ClienteEcommerceResponseDTO(c.getId(), c.getUsuario().getNome(),
                c.getUsuario().getEmail(), c.getCpf(), c.getTelefone(), c.getDataNascimento(),
                c.getCadastroCompleto(), c.getVersion());
    }
}
