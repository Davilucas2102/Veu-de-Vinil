package br.unitins.tp1.dto;

import br.unitins.tp1.model.Musica;

/** Faixa exibida na pagina de detalhes do vinil. */
public record MusicaEcommerceResponseDTO(String titulo, Integer faixa, Integer duracao) {
    public static MusicaEcommerceResponseDTO fromEntity(Musica m) {
        return new MusicaEcommerceResponseDTO(m.getTitulo(), m.getFaixa(), m.getDuracao());
    }
}
