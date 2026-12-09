package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.EstiloMusical;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EstiloMusicalRepository implements PanacheRepository<EstiloMusical> {

    public List<EstiloMusical> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public EstiloMusical findByNomeExato(String nome) {
        return find("lower(nome) = lower(?1)", nome).firstResult();
    }
}
