package br.unitins.tp1.dto;

public record LoginResponseDTO(
    String accessToken,
    String refreshToken,
    String tokenType,
    Long expiresIn,
    UsuarioResponseDTO usuario
) {}
