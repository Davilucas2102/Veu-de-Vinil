package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public List<Usuario> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public Usuario findByEmail(String email) {
        return find("lower(email) = lower(?1)", email).firstResult();
    }

    public Usuario findByKeycloakId(String keycloakId) {
        return find("keycloakId = ?1", keycloakId).firstResult();
    }
}
