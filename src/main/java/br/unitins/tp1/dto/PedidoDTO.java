package br.unitins.tp1.dto;

import java.util.List;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import br.unitins.tp1.model.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoDTO(
    @NotNull(message = "O endereco de entrega deve ser informado.") @Positive(message = "Endereco invalido.") Long idEnderecoEntrega,
    @NotNull(message = "A forma de pagamento deve ser informada.") FormaPagamento formaPagamento,
    @NotNull(message = "O valor total esperado deve ser informado.")
    @DecimalMin(value = "0.01", message = "Valor total deve ser positivo.")
    @Digits(integer = 8, fraction = 2, message = "Valor total invalido.") BigDecimal valorTotal,
    @NotEmpty(message = "O pedido deve conter ao menos um item.") List<@NotNull @Valid ItemPedidoDTO> itens
) {}
