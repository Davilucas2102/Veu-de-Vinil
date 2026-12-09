package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlteracaoSenhaDTO(
    @NotBlank @Size(max = 60) String senhaAtual,
    @NotBlank @Size(min = 6, max = 60) String novaSenha
) {
    @Override public String toString() { return "AlteracaoSenhaDTO[credenciais omitidas]"; }
}
