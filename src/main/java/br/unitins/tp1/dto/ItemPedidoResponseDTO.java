package br.unitins.tp1.dto;

import java.math.BigDecimal;
import br.unitins.tp1.model.ItemPedido;

public record ItemPedidoResponseDTO(
    Long idVinil,
    String tituloVinil,
    Integer quantidade,
    BigDecimal precoUnitario,
    BigDecimal subtotal
) {
    public static ItemPedidoResponseDTO fromEntity(ItemPedido item) {
        return new ItemPedidoResponseDTO(
            item.getVinil().getId(),
            item.getVinil().getTitulo(),
            item.getQuantidade(),
            item.getPrecoUnitario(),
            item.getSubtotal()
        );
    }
}
