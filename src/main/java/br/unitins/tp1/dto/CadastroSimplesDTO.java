package br.unitins.tp1.dto;

import jakarta.validation.constraints.*;

public record CadastroSimplesDTO(
    @NotBlank @Size(min = 2, max = 100) String nome,
    @NotBlank @Email @Size(max = 100) String email,
    @NotBlank @Size(min = 6, max = 60) String senha
) {}
