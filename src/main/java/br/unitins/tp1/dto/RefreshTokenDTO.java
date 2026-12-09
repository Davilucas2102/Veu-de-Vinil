package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenDTO(
    @NotBlank(message = "O refresh token deve ser informado.") String refreshToken
) {}
