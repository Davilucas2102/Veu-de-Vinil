package br.unitins.tp1.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record EstiloMusicalDTO(@NotBlank @Size(min=2,max=80) String nome, @Size(max=300) String descricao,
    @jakarta.validation.constraints.PositiveOrZero Long version
) {
    public EstiloMusicalDTO(String nome, String descricao) {
        this(nome, descricao, null);
    }
}
