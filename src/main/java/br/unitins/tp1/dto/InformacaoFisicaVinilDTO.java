package br.unitins.tp1.dto;

import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.InformacaoFisicaVinil;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InformacaoFisicaVinilDTO(
    @NotNull(message = "Informe se o album e duplo.") Boolean albumDuplo,
    @NotNull(message = "A cor do disco deve ser informada.") CorDisco corDisco,
    @NotNull(message = "Informe se possui encarte.") Boolean possuiEncarte,
    @NotNull(message = "Informe se possui poster.") Boolean possuiPoster,
    @Size(max = 30) String gramatura,
    @Size(max = 30) String tamanho
) {
    public static InformacaoFisicaVinilDTO fromEntity(InformacaoFisicaVinil i) {
        if (i == null) {
            return null;
        }
        return new InformacaoFisicaVinilDTO(i.getAlbumDuplo(), i.getCorDisco(), i.getPossuiEncarte(),
                i.getPossuiPoster(), i.getGramatura(), i.getTamanho());
    }
}
