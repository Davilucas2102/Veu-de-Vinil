package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.dto.PedidoDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
    @Mock UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock EnderecoRepository enderecoRepository;
    @Mock VinilRepository vinilRepository;
    @Mock PedidoRepository pedidoRepository;
    @InjectMocks PedidoServiceImpl service;

    private PedidoDTO dto(ItemPedidoDTO... itens) {
        return new PedidoDTO(8L, FormaPagamento.PIX, new BigDecimal("499.70"), List.of(itens));
    }

    private Cliente clienteLogado() {
        Cliente cliente = new Cliente(); cliente.setId(3L);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(cliente);
        return cliente;
    }

    private Cliente comEndereco() {
        Cliente cliente = clienteLogado();
        Endereco endereco = new Endereco(); endereco.setId(8L); endereco.setCliente(cliente);
        when(enderecoRepository.findByIdAndClienteId(8L, 3L)).thenReturn(endereco);
        return cliente;
    }

    private Vinil vinil(Long id, int estoque, String preco) {
        Vinil vinil = new Vinil(); vinil.setId(id); vinil.setTitulo("Album " + id);
        vinil.setEstoque(estoque); vinil.setPreco(new BigDecimal(preco));
        vinil.setStatus(StatusVinil.DISPONIVEL);
        when(vinilRepository.findByIdParaCompra(id)).thenReturn(vinil);
        return vinil;
    }

    @Test void compraCalculaTotalAgrupaItensEAtualizaEstoque() {
        Cliente cliente = comEndereco();
        Vinil a = vinil(1L, 3, "159.90");
        Vinil b = vinil(2L, 5, "20.00");
        doAnswer(invocacao -> {
            Pedido pedido = invocacao.getArgument(0);
            assertSame(cliente, pedido.getCliente());
            assertEquals(8L, pedido.getEnderecoEntrega().getId());
            assertTrue(pedido.getItens().stream().allMatch(i -> i.getPedido() == pedido));
            pedido.setId(42L);
            return null;
        }).when(pedidoRepository).persistAndFlush(any(Pedido.class));
        var resposta = service.comprar(dto(new ItemPedidoDTO(2L, 1),
                new ItemPedidoDTO(1L, 2), new ItemPedidoDTO(1L, 1)));
        assertEquals(42L, resposta.id());
        assertEquals(new BigDecimal("499.70"), resposta.valorTotal());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, resposta.status());
        assertEquals(FormaPagamento.PIX, resposta.formaPagamento());
        assertEquals(2, resposta.itens().size());
        assertEquals(3, resposta.itens().get(0).quantidade());
        assertEquals(new BigDecimal("479.70"), resposta.itens().get(0).subtotal());
        assertEquals(0, a.getEstoque());
        assertEquals(StatusVinil.ESGOTADO, a.getStatus());
        assertEquals(4, b.getEstoque());
        assertEquals(StatusVinil.DISPONIVEL, b.getStatus());
        var ordem = inOrder(vinilRepository);
        ordem.verify(vinilRepository).findByIdParaCompra(1L);
        ordem.verify(vinilRepository).findByIdParaCompra(2L);
        verify(pedidoRepository).persistAndFlush(any(Pedido.class));
    }

    @Test void estoqueInsuficienteNaoAlteraNenhumItem() {
        comEndereco();
        Vinil a = vinil(1L, 5, "10.00");
        Vinil b = vinil(2L, 1, "20.00");
        assertThrows(ConflictException.class, () -> service.comprar(dto(
                new ItemPedidoDTO(1L, 2), new ItemPedidoDTO(2L, 2))));
        assertEquals(5, a.getEstoque());
        assertEquals(1, b.getEstoque());
        verifyNoInteractions(pedidoRepository);
    }

    @Test void itensRepetidosNaoContornamEstoque() {
        comEndereco();
        Vinil a = vinil(1L, 3, "10.00");
        assertThrows(ConflictException.class, () -> service.comprar(dto(
                new ItemPedidoDTO(1L, 2), new ItemPedidoDTO(1L, 2))));
        assertEquals(3, a.getEstoque());
        verifyNoInteractions(pedidoRepository);
    }

    @Test void enderecoDeOutroClienteNaoPodeSerUsado() {
        clienteLogado();
        assertThrows(NotFoundException.class, () -> service.comprar(dto(new ItemPedidoDTO(1L, 1))));
        verify(enderecoRepository).findByIdAndClienteId(8L, 3L);
        verifyNoInteractions(vinilRepository, pedidoRepository);
    }

    @Test void vinilInexistente() {
        comEndereco();
        assertThrows(NotFoundException.class, () -> service.comprar(dto(new ItemPedidoDTO(99L, 1))));
        verifyNoInteractions(pedidoRepository);
    }

    @Test void vinilIndisponivel() {
        comEndereco();
        Vinil a = vinil(1L, 3, "10.00");
        a.setStatus(StatusVinil.INDISPONIVEL);
        assertThrows(ConflictException.class, () -> service.comprar(dto(new ItemPedidoDTO(1L, 1))));
        assertEquals(3, a.getEstoque());
        verifyNoInteractions(pedidoRepository);
    }

    @Test void quantidadeInvalida() {
        clienteLogado();
        assertThrows(BadRequestException.class, () -> service.comprar(dto(new ItemPedidoDTO(1L, 0))));
        verifyNoInteractions(enderecoRepository, vinilRepository, pedidoRepository);
    }

    @Test void clienteSemVinculoNaoCompra() {
        when(usuarioAutenticadoService.getClienteLogado()).thenThrow(new ForbiddenException());
        assertThrows(ForbiddenException.class, () -> service.comprar(dto(new ItemPedidoDTO(1L, 1))));
        verifyNoInteractions(enderecoRepository, vinilRepository, pedidoRepository);
    }

    private Pedido pedidoHistorico(Cliente cliente, long id) {
        Pedido pedido = new Pedido(); pedido.setId(id); pedido.setCliente(cliente);
        pedido.setDataPedido(java.time.LocalDateTime.of(2026, 12, 2, 12, 0));
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setFormaPagamento(FormaPagamento.PIX);
        pedido.setValorTotal(new BigDecimal("40.00"));
        Endereco endereco = new Endereco(); endereco.setId(8L); endereco.setCliente(cliente);
        pedido.setEnderecoEntrega(endereco);
        Vinil vinil = new Vinil(); vinil.setId(7L); vinil.setTitulo("Album");
        vinil.setPreco(new BigDecimal("99.00"));
        ItemPedido item = new ItemPedido(); item.setVinil(vinil); item.setQuantidade(2);
        item.setPrecoUnitario(new BigDecimal("20.00")); item.setSubtotal(new BigDecimal("40.00"));
        pedido.adicionarItem(item);
        return pedido;
    }

    @Test void historicoUsaClienteLogadoEPrecosRegistrados() {
        Cliente a = clienteLogado();
        Cliente b = new Cliente(); b.setId(4L);
        when(pedidoRepository.findByClienteId(3L)).thenReturn(List.of(pedidoHistorico(a, 41L)));
        when(pedidoRepository.findByClienteId(4L)).thenReturn(List.of(pedidoHistorico(b, 42L)));
        var primeiro = service.historico().get(0);
        assertEquals(41L, primeiro.id());
        assertEquals(java.time.LocalDateTime.of(2026, 12, 2, 12, 0), primeiro.dataPedido());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, primeiro.status());
        assertEquals(new BigDecimal("40.00"), primeiro.valorTotal());
        assertEquals("Album", primeiro.itens().get(0).tituloVinil());
        assertEquals(2, primeiro.itens().get(0).quantidade());
        assertEquals(new BigDecimal("20.00"), primeiro.itens().get(0).precoUnitario());
        assertEquals(new BigDecimal("40.00"), primeiro.itens().get(0).subtotal());
        verify(pedidoRepository).findByClienteId(3L);
        verify(pedidoRepository, never()).findByClienteId(4L);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(b);
        assertEquals(42L, service.historico().get(0).id());
        verify(pedidoRepository).findByClienteId(4L);
        verifyNoInteractions(vinilRepository, enderecoRepository);
    }

    @Test void historicoSemPedidosRetornaListaVazia() {
        clienteLogado();
        when(pedidoRepository.findByClienteId(3L)).thenReturn(List.of());
        assertTrue(service.historico().isEmpty());
    }

    @Test void historicoSemVinculoNaoConsultaPedidos() {
        when(usuarioAutenticadoService.getClienteLogado()).thenThrow(new ForbiddenException());
        assertThrows(ForbiddenException.class, service::historico);
        verifyNoInteractions(pedidoRepository);
    }

    @Test void valorManipuladoNaoAlteraEstoqueNemCriaPedido() {
        comEndereco();
        Vinil a = vinil(1L, 3, "20.00");
        var dto = new PedidoDTO(8L, FormaPagamento.PIX, new BigDecimal("1.00"), List.of(new ItemPedidoDTO(1L, 2)));
        assertThrows(ConflictException.class, () -> service.comprar(dto));
        assertEquals(3, a.getEstoque());
        verifyNoInteractions(pedidoRepository);
    }

    @Test void valorAusenteRejeitadoAntesDeConsultarEstoque() {
        clienteLogado();
        var dto = new PedidoDTO(8L, FormaPagamento.PIX, null, List.of(new ItemPedidoDTO(1L, 1)));
        assertThrows(BadRequestException.class, () -> service.comprar(dto));
        verifyNoInteractions(enderecoRepository, vinilRepository, pedidoRepository);
    }

    @Test void valorComTresCasasDecimaisRejeitado() {
        clienteLogado();
        var dto = new PedidoDTO(8L, FormaPagamento.PIX, new BigDecimal("10.001"), List.of(new ItemPedidoDTO(1L, 1)));
        assertThrows(BadRequestException.class, () -> service.comprar(dto));
        verifyNoInteractions(enderecoRepository, vinilRepository, pedidoRepository);
    }

    @Test void valorAcimaDoLimiteNaoAlteraEstoque() {
        comEndereco();
        Vinil a = vinil(1L, 2, "99999999.99");
        assertThrows(BadRequestException.class, () -> service.comprar(dto(new ItemPedidoDTO(1L, 2))));
        assertEquals(2, a.getEstoque());
        verifyNoInteractions(pedidoRepository);
    }
}
