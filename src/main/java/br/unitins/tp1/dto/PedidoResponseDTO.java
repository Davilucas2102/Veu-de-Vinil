package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;

public record PedidoResponseDTO(
    Long id,
    LocalDateTime dataPedido,
    BigDecimal valorTotal,
    StatusPedido status,
    FormaPagamento formaPagamento,
    EnderecoResponseDTO enderecoEntrega,
    List<ItemPedidoResponseDTO> itens
) {
    public static PedidoResponseDTO fromEntity(Pedido p) {
        return new PedidoResponseDTO(
            p.getId(),
            p.getDataPedido(),
            p.getValorTotal(),
            p.getStatus(),
            p.getFormaPagamento(),
            EnderecoResponseDTO.fromEntity(p.getEnderecoEntrega()),
            p.getItens().stream().map(ItemPedidoResponseDTO::fromEntity).toList()
        );
    }
}
