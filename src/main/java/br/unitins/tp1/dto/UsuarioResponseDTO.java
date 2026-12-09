package br.unitins.tp1.dto;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;

// nunca devolve a senha
public record UsuarioResponseDTO(
    Long id,
    String nome,
    String email,
    String cargo,
    Perfil perfil,
    Boolean ativo, long version, java.time.LocalDateTime dataCriacao, java.time.LocalDateTime dataAtualizacao) {
    public static UsuarioResponseDTO fromEntity(Usuario u) {
        return new UsuarioResponseDTO(
            u.getId(),
            u.getNome(),
            u.getEmail(),
            u.getCargo(),
            u.getPerfil(),
            u.getAtivo(), u.getVersion(), u.getDataCriacao(), u.getDataAtualizacao());
    }
}
