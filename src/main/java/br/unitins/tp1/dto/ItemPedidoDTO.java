package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoDTO(
    @NotNull(message = "O vinil deve ser informado.") @Positive(message = "Vinil invalido.") Long idVinil,
    @NotNull(message = "A quantidade deve ser informada.") @Positive(message = "A quantidade deve ser maior que zero.") Integer quantidade
) {}
