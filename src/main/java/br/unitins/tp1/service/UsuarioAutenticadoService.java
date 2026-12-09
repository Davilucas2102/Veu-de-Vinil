package br.unitins.tp1.service;

import org.eclipse.microprofile.jwt.JsonWebToken;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

/**
 * Resolve o Usuario e o Cliente logados a partir do token JWT (Keycloak).
 */
@RequestScoped
public class UsuarioAutenticadoService {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    JsonWebToken jwt;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    ClienteRepository clienteRepository;

    public Usuario getUsuarioLogado() {
        if (securityIdentity == null || securityIdentity.isAnonymous()) {
            throw new WebApplicationException("Usuario nao autenticado.", Response.Status.UNAUTHORIZED);
        }

        Usuario usuario = null;
        String subject = jwt != null ? jwt.getSubject() : null;
        if (subject != null && !subject.isBlank()) {
            usuario = usuarioRepository.findByKeycloakId(subject);
        }

        if (usuario == null) {
            throw new NotFoundException("Usuario autenticado nao encontrado na base local.");
        }
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ForbiddenException("Usuario inativo.");
        }
        return usuario;
    }

    public Cliente getClienteLogado() {
        // Para dados privados, somente o identificador imutavel do JWT e aceito.
        if (securityIdentity == null || securityIdentity.isAnonymous()) {
            throw new WebApplicationException("Usuario nao autenticado.", Response.Status.UNAUTHORIZED);
        }
        String subject = jwt != null ? jwt.getSubject() : null;
        Usuario usuario = subject == null || subject.isBlank() ? null : usuarioRepository.findByKeycloakId(subject);
        if (usuario == null || usuario.getPerfil() != Perfil.CLIENTE || !Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ForbiddenException("Cliente ativo vinculado ao Keycloak nao encontrado. Faca login pela API.");
        }
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId());
        if (cliente == null) {
            throw new ForbiddenException("Apenas clientes possuem acesso a este recurso.");
        }
        return cliente;
    }

}
