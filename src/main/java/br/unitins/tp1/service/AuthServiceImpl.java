package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.LoginResponseDTO;
import br.unitins.tp1.dto.RefreshTokenDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.service.KeycloakService.KeycloakToken;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AuthServiceImpl implements AuthService {
    private static final Logger LOG = Logger.getLogger(AuthServiceImpl.class);

    @Inject
    KeycloakService keycloakService;

    @Inject
    UsuarioRepository usuarioRepository;

    private LoginResponseDTO autenticar(LoginDTO dto) {
        LOG.debug("AuthServiceImpl.login: processando operacao");
        KeycloakToken token = keycloakService.autenticar(dto.email(), dto.senha());
        Usuario usuario = usuarioRepository.findByEmail(dto.email());
        if (usuario == null) {
            throw new NotFoundException("Usuario nao encontrado na base local.");
        }
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new WebApplicationException("Usuario inativo.", Response.Status.FORBIDDEN);
        }
        if (usuario.getKeycloakId() == null || usuario.getKeycloakId().isBlank()) {
            String keycloakId = keycloakService.buscarIdPorEmail(usuario.getEmail());
            if (keycloakId == null || keycloakId.isBlank()) {
                throw new ForbiddenException("Usuario sem vinculo com Keycloak.");
            }
            usuario.setKeycloakId(keycloakId);
        }
        return new LoginResponseDTO(
                token.accessToken(),
                token.refreshToken(),
                token.tokenType(),
                token.expiresIn(),
                UsuarioResponseDTO.fromEntity(usuario)
        );
    }

    @Override
    @Transactional
    public LoginResponseDTO loginPorPerfil(LoginDTO dto, Perfil perfilEsperado) {
        LOG.debug("AuthServiceImpl.loginPorPerfil: processando operacao");
        LoginResponseDTO resposta = autenticar(dto);
        if (resposta.usuario().perfil() != perfilEsperado) {
            throw new ForbiddenException("Acesso negado para este tipo de usuario.");
        }
        return resposta;
    }

    @Override
    public LoginResponseDTO refresh(RefreshTokenDTO dto) {
        LOG.debug("AuthServiceImpl.refresh: processando operacao");
        KeycloakToken token = keycloakService.renovarToken(dto.refreshToken());
        return new LoginResponseDTO(
                token.accessToken(),
                token.refreshToken(),
                token.tokenType(),
                token.expiresIn(),
                null
        );
    }
}
