package br.unitins.tp1.dto;

import br.unitins.tp1.model.EstiloMusical;

public record EstiloMusicalResponseDTO(Long id, String nome, String descricao, long version, java.time.LocalDateTime dataCriacao, java.time.LocalDateTime dataAtualizacao) {
    public static EstiloMusicalResponseDTO fromEntity(EstiloMusical e) {
        return new EstiloMusicalResponseDTO(e.getId(), e.getNome(), e.getDescricao(), e.getVersion(), e.getDataCriacao(), e.getDataAtualizacao());
    }
}
