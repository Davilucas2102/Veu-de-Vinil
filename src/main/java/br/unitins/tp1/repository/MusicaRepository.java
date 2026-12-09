package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.Musica;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MusicaRepository implements PanacheRepository<Musica> {

    public List<Musica> findByTitulo(String titulo) {
        return find("upper(titulo) LIKE upper(?1)", "%" + titulo + "%").list();
    }

    public List<Musica> findByVinil(Long idVinil) {
        return find("vinil.id = ?1 ORDER BY faixa ASC", idVinil).list();
    }
}
