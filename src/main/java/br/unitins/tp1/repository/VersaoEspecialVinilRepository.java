package br.unitins.tp1.repository;
import java.util.List;
import br.unitins.tp1.model.VersaoEspecialVinil;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class VersaoEspecialVinilRepository implements PanacheRepository<VersaoEspecialVinil> {
    public List<VersaoEspecialVinil> findByVinilBase(Long id) {
        return find("vinilBase.id = ?1 order by id", id).list();
    }

}
