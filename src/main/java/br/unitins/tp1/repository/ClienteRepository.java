package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.Cliente;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ClienteRepository implements PanacheRepository<Cliente> {

    public List<Cliente> findByNome(String nome) {
        return find("upper(usuario.nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public Cliente findByUsuarioId(Long idUsuario) {
        return find("usuario.id = ?1", idUsuario).firstResult();
    }

    public Cliente findByEmail(String email) {
        return find("lower(usuario.email) = lower(?1)", email).firstResult();
    }

    public Cliente findByCpf(String cpf) {
        return find("cpf = ?1", cpf).firstResult();
    }
}
