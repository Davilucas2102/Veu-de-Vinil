package br.unitins.tp1.repository;

import java.time.LocalDateTime;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenRecuperacaoSenhaRepository implements PanacheRepository<TokenRecuperacaoSenha> {

    public TokenRecuperacaoSenha findByToken(String token) {
        return find("token = ?1", token).firstResult();
    }
    public boolean emissaoRecente(Usuario usuario, LocalDateTime limite) {
        return count("usuario = ?1 and utilizado = false and expiraEm > ?2", usuario, limite) > 0;
    }

    public void invalidarDoUsuario(Usuario usuario) {
        update("utilizado = true where usuario = ?1 and utilizado = false", usuario);
    }
}
