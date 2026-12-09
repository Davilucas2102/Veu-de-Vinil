package br.unitins.tp1.dto;

import br.unitins.tp1.model.Musica;

public record MusicaResponseDTO(Long id, String titulo, Integer faixa, Integer duracao, long version, java.time.LocalDateTime dataCriacao, java.time.LocalDateTime dataAtualizacao) {
    public static MusicaResponseDTO fromEntity(Musica m) {
        return new MusicaResponseDTO(m.getId(), m.getTitulo(), m.getFaixa(), m.getDuracao(), m.getVersion(), m.getDataCriacao(), m.getDataAtualizacao());
    }
}
