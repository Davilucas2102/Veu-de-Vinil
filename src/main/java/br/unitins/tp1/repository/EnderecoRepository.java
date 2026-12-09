package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.Endereco;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public List<Endereco> findByClienteId(Long idCliente) {
        return find("cliente.id = ?1 ORDER BY principal DESC, id ASC", idCliente).list();
    }

    public Endereco findByIdAndClienteId(Long id, Long idCliente) {
        return find("id = ?1 AND cliente.id = ?2", id, idCliente).firstResult();
    }
}
