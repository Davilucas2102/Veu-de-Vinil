package br.unitins.tp1.dto;

import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.InformacaoFisicaVinil;

/** Caracteristicas fisicas para consulta pelo comprador, separadas do DTO de cadastro. */
public record InformacaoFisicaEcommerceResponseDTO(
        Boolean albumDuplo, CorDisco corDisco, Boolean possuiEncarte,
        Boolean possuiPoster, String gramatura, String tamanho) {
    public static InformacaoFisicaEcommerceResponseDTO fromEntity(InformacaoFisicaVinil i) {
        if (i == null) return null;
        return new InformacaoFisicaEcommerceResponseDTO(i.getAlbumDuplo(), i.getCorDisco(),
                i.getPossuiEncarte(), i.getPossuiPoster(), i.getGramatura(), i.getTamanho());
    }
}
