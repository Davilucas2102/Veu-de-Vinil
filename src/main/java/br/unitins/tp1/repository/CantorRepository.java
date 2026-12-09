package br.unitins.tp1.repository;
import java.util.List;
import br.unitins.tp1.model.Cantor;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class CantorRepository implements PanacheRepository<Cantor> {
    public List<Cantor> findByNome(String nome) { return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list(); }
}
