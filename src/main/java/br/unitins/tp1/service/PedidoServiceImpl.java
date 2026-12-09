package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;
import java.util.TreeMap;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.dto.PedidoDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.PedidoRepository;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {
    private static final Logger LOG = Logger.getLogger(PedidoServiceImpl.class);
    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("99999999.99");

    @Inject UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject EnderecoRepository enderecoRepository;
    @Inject VinilRepository vinilRepository;
    @Inject PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public PedidoResponseDTO comprar(PedidoDTO dto) {
        LOG.debug("PedidoServiceImpl.comprar: processando operacao");
        Cliente cliente = usuarioAutenticadoService.getClienteLogado();
        Map<Long, Integer> quantidades = validarEAgrupar(dto);
        Endereco endereco = enderecoRepository.findByIdAndClienteId(dto.idEnderecoEntrega(), cliente.getId());
        if (endereco == null) {
            throw new NotFoundException("Endereco de entrega nao encontrado para o cliente.");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setEnderecoEntrega(endereco);
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setFormaPagamento(dto.formaPagamento());
        // O projeto registra o pedido, mas nao processa pagamentos reais.
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        BigDecimal total = new BigDecimal("0.00");

        // TreeMap garante ordem de bloqueio por ID para compras concorrentes.
        for (var entrada : quantidades.entrySet()) {
            Long id = entrada.getKey();
            int quantidade = entrada.getValue();
            Vinil vinil = vinilRepository.findByIdParaCompra(id);
            if (vinil == null) {
                throw new NotFoundException("Vinil nao encontrado: " + id);
            }
            if (vinil.getStatus() != StatusVinil.DISPONIVEL || vinil.getEstoque() == null
                    || vinil.getEstoque() < quantidade) {
                throw new ConflictException("Vinil indisponivel ou estoque insuficiente: " + id);
            }
            BigDecimal preco = vinil.getPreco();
            if (preco == null || preco.signum() <= 0) {
                throw new ConflictException("Preco invalido para o vinil: " + id);
            }
            BigDecimal subtotal = preco.multiply(BigDecimal.valueOf(quantidade));
            total = total.add(subtotal);
            if (total.compareTo(VALOR_MAXIMO) > 0) {
                throw new BadRequestException("Valor do pedido excede o limite permitido.");
            }
            ItemPedido item = new ItemPedido();
            item.setVinil(vinil);
            item.setQuantidade(quantidade);
            item.setPrecoUnitario(preco);
            item.setSubtotal(subtotal);
            pedido.adicionarItem(item);
        }

        if (total.compareTo(dto.valorTotal()) != 0) {
            LOG.warn("Compra recusada: valor informado diverge do valor calculado no servidor.");
            throw new ConflictException("O valor do pedido mudou. Consulte os precos e confirme novamente.");
        }
        // So altera estoque depois de validar todos os itens.
        for (ItemPedido item : pedido.getItens()) {
            Vinil vinil = item.getVinil();
            int restante = vinil.getEstoque() - item.getQuantidade();
            vinil.setEstoque(restante);
            if (restante == 0) {
                vinil.setStatus(StatusVinil.ESGOTADO);
            }
        }
        pedido.setValorTotal(total);
        // Cascade ALL grava os itens. Falhas de persistencia revertem toda a transacao.
        pedidoRepository.persistAndFlush(pedido);
        LOG.info("Pedido preparado para confirmacao.");
        return PedidoResponseDTO.fromEntity(pedido);
    }

    @Override
    @Transactional
    public List<PedidoResponseDTO> historico() {
        Cliente cliente = usuarioAutenticadoService.getClienteLogado();
        return pedidoRepository.findByClienteId(cliente.getId()).stream()
                .map(PedidoResponseDTO::fromEntity).toList();
    }

    private Map<Long, Integer> validarEAgrupar(PedidoDTO dto) {
        if (dto == null || dto.idEnderecoEntrega() == null || dto.idEnderecoEntrega() <= 0
                || dto.formaPagamento() == null || dto.itens() == null || dto.itens().isEmpty()) {
            throw new BadRequestException("Informe endereco, forma de pagamento e itens do pedido.");
        }
        BigDecimal esperado = dto.valorTotal();
        if (esperado == null || esperado.signum() <= 0 || esperado.scale() > 2
                || esperado.compareTo(VALOR_MAXIMO) > 0) {
            throw new BadRequestException("Informe um valor total positivo com ate duas casas decimais.");
        }
        Map<Long, Integer> quantidades = new TreeMap<>();
        for (ItemPedidoDTO item : dto.itens()) {
            if (item == null || item.idVinil() == null || item.idVinil() <= 0
                    || item.quantidade() == null || item.quantidade() <= 0) {
                throw new BadRequestException("Vinil ou quantidade invalida.");
            }
            long soma = (long) quantidades.getOrDefault(item.idVinil(), 0) + item.quantidade();
            if (soma > Integer.MAX_VALUE) {
                throw new BadRequestException("Quantidade total invalida.");
            }
            quantidades.put(item.idVinil(), (int) soma);
        }
        return quantidades;
    }
}
