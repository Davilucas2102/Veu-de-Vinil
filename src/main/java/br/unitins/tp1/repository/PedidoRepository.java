package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.Pedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    public List<Pedido> findByClienteId(Long idCliente) {
        return find("cliente.id = ?1 ORDER BY dataPedido DESC, id DESC", idCliente).list();
    }

    public Pedido findByIdAndClienteId(Long id, Long idCliente) {
        return find("id = ?1 AND cliente.id = ?2", id, idCliente).firstResult();
    }
}
