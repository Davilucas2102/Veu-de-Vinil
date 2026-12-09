package br.unitins.tp1.dto;

import br.unitins.tp1.model.Cantor;
import br.unitins.tp1.model.TipoArtista;

/** Dados publicos do artista, sem identificadores administrativos ou auditoria. */
public record CantorEcommerceResponseDTO(String nome, TipoArtista tipo, String pais) {
    public static CantorEcommerceResponseDTO fromEntity(Cantor c) {
        return new CantorEcommerceResponseDTO(c.getNome(), c.getTipo(), c.getPais());
    }
}
