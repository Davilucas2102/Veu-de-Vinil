package br.unitins.tp1.dto;

import br.unitins.tp1.model.TipoArtista;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CantorDTO(
    @NotBlank @Size(min = 2, max = 100) String nome,
    @NotNull TipoArtista tipo,
    @Size(max = 60) String pais,
    @jakarta.validation.constraints.PositiveOrZero Long version
) {
    public CantorDTO(String nome, TipoArtista tipo, String pais) {
        this(nome, tipo, pais, null);
    }
}
