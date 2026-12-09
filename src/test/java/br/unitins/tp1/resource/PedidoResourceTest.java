package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.service.PedidoService;
import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoResourceTest {
    @Mock PedidoService service;
    @InjectMocks PedidoResource resource;

    @Test void compraRetorna201ComPedido() {
        var dto = new PedidoDTO(8L, FormaPagamento.PIX, new java.math.BigDecimal("10.00"), List.of(new ItemPedidoDTO(1L, 1)));
        var esperado = new PedidoResponseDTO(42L, LocalDateTime.now(), new BigDecimal("159.90"),
                StatusPedido.AGUARDANDO_PAGAMENTO, FormaPagamento.PIX, null, List.of());
        when(service.comprar(dto)).thenReturn(esperado);
        var resposta = resource.comprar(dto);
        assertEquals(201, resposta.getStatus());
        assertEquals(esperado, resposta.getEntity());
        verify(service).comprar(dto);
    }

    @Test void historicoRetornaPedidosDoServico() {
        var pedido = new PedidoResponseDTO(42L, LocalDateTime.now(), new BigDecimal("159.90"),
                StatusPedido.AGUARDANDO_PAGAMENTO, FormaPagamento.PIX, null, List.of());
        when(service.historico()).thenReturn(List.of(pedido));
        assertEquals(List.of(pedido), resource.historico());
        verify(service).historico();
    }

    @Test void historicoVazio() {
        when(service.historico()).thenReturn(List.of());
        assertTrue(resource.historico().isEmpty());
    }

    @Test void recursoRestritoAoPerfilCliente() {
        assertArrayEquals(new String[]{"CLIENTE"}, PedidoResource.class.getAnnotation(RolesAllowed.class).value());
    }
}
