package br.unitins.tp1.dto;

import java.time.LocalDate;
import br.unitins.tp1.model.Cliente;

public record ClienteResponseDTO(
    Long id,
    Long idUsuario,
    String nome,
    String email,
    String cpf,
    String telefone,
    LocalDate dataNascimento,
    Boolean cadastroCompleto,
    Boolean ativo, long version, java.time.LocalDateTime dataCriacao, java.time.LocalDateTime dataAtualizacao) {
    public static ClienteResponseDTO fromEntity(Cliente c) {
        return new ClienteResponseDTO(
            c.getId(),
            c.getUsuario().getId(),
            c.getUsuario().getNome(),
            c.getUsuario().getEmail(),
            c.getCpf(),
            c.getTelefone(),
            c.getDataNascimento(),
            c.getCadastroCompleto(),
            c.getUsuario().getAtivo(), c.getVersion(), c.getDataCriacao(), c.getDataAtualizacao());
    }
}
