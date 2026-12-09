package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlteracaoSenhaDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.util.SenhaUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;

@ApplicationScoped
public class AlteracaoSenhaServiceImpl implements AlteracaoSenhaService {
    private static final Logger LOG = Logger.getLogger(AlteracaoSenhaServiceImpl.class);
    @Inject UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject UsuarioRepository usuarioRepository;
    @Inject KeycloakService keycloakService;

    @Override
    @Transactional
    public void alterar(AlteracaoSenhaDTO dto) {
        LOG.debug("AlteracaoSenhaServiceImpl.alterar: processando operacao");
        if (dto == null || dto.senhaAtual() == null || dto.senhaAtual().isBlank()
                || dto.senhaAtual().length() > 60 || dto.novaSenha() == null
                || dto.novaSenha().isBlank() || dto.novaSenha().length() < 6
                || dto.novaSenha().length() > 60 || dto.novaSenha().equals(dto.senhaAtual())) {
            throw new BadRequestException("Informe uma nova senha diferente da atual, com 6 a 60 caracteres.");
        }
        Usuario usuario = usuarioAutenticadoService.getClienteLogado().getUsuario();
        // Serializa alteracoes de senha da mesma conta neste servico.
        usuarioRepository.getEntityManager().refresh(usuario, LockModeType.PESSIMISTIC_WRITE);
        if (!Boolean.TRUE.equals(usuario.getAtivo()) || usuario.getPerfil() != br.unitins.tp1.model.Perfil.CLIENTE
                || usuario.getKeycloakId() == null || usuario.getKeycloakId().isBlank()) {
            throw new ForbiddenException("Cliente ativo vinculado ao Keycloak necessario.");
        }
        // Keycloak e a fonte de verdade para a senha atual.
        keycloakService.autenticar(usuario.getEmail(), dto.senhaAtual());
        usuario.setSenha(SenhaUtil.hash(dto.novaSenha()));
        usuarioRepository.flush();
        // Uma falha externa provoca rollback da transacao local.
        keycloakService.atualizarSenha(usuario.getKeycloakId(), dto.novaSenha());
    }
}
