package br.unitins.tp1.dto;

import br.unitins.tp1.model.Cantor;
import br.unitins.tp1.model.TipoArtista;

public record CantorResponseDTO(Long id, String nome, TipoArtista tipo, String pais, long version, java.time.LocalDateTime dataCriacao, java.time.LocalDateTime dataAtualizacao) {
    public static CantorResponseDTO fromEntity(Cantor c) {
        return new CantorResponseDTO(c.getId(), c.getNome(), c.getTipo(), c.getPais(), c.getVersion(), c.getDataCriacao(), c.getDataAtualizacao());
    }
}
