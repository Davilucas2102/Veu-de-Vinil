package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
    @NotBlank(message = "O email deve ser informado.") @Email(message = "Email invalido.") String email,
    @NotBlank(message = "A senha deve ser informada.") String senha
) {}
