package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// duracao em segundos
public record MusicaDTO(
    @NotBlank @Size(min = 2, max = 100) String titulo,
    @NotNull @Positive Integer faixa,
    @NotNull @Positive Integer duracao,
    @NotNull @Positive Long idVinil,
    @jakarta.validation.constraints.PositiveOrZero Long version
) {
    public MusicaDTO(String titulo, Integer faixa, Integer duracao, Long idVinil) {
        this(titulo, faixa, duracao, idVinil, null);
    }
}
