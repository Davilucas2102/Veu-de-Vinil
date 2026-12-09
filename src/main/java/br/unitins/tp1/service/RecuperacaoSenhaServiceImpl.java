package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.TokenRecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.util.SenhaUtil;
import br.unitins.tp1.util.TokenRecuperacaoUtil;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import org.jboss.logging.Logger;

@ApplicationScoped
public class RecuperacaoSenhaServiceImpl implements RecuperacaoSenhaService {
    private static final Logger LOG = Logger.getLogger(RecuperacaoSenhaServiceImpl.class);
    private static final int VALIDADE_MINUTOS = 15;
    @Inject UsuarioRepository usuarioRepository;
    @Inject TokenRecuperacaoSenhaRepository tokenRepository;
    @Inject KeycloakService keycloakService;
    @Inject Mailer mailer;

    @Override
    @Transactional
    public void solicitar(EsqueciSenhaDTO dto) {
        LOG.debug("RecuperacaoSenhaServiceImpl.solicitar: processando operacao");
        Usuario u = usuarioRepository.findByEmail(dto.email());
        if (u == null) return;
        // Mesma ordem de bloqueio da redefinicao: primeiro o usuario.
        usuarioRepository.getEntityManager().refresh(u, LockModeType.PESSIMISTIC_WRITE);
        if (!Boolean.TRUE.equals(u.getAtivo()) || !u.getEmail().equalsIgnoreCase(dto.email())) return;
        LocalDateTime agora = LocalDateTime.now(ZoneOffset.UTC);
        if (tokenRepository.emissaoRecente(u, agora.plusMinutes(VALIDADE_MINUTOS).minusMinutes(1))) return;
        // Contas iniciais do import.sql ainda podem nao ter o ID local do Keycloak.
        if (u.getKeycloakId() == null || u.getKeycloakId().isBlank()) {
            try {
                String id = keycloakService.buscarIdPorEmail(u.getEmail());
                if (id == null || id.isBlank()) return;
                u.setKeycloakId(id);
            } catch (RuntimeException e) {
                LOG.warn("Nao foi possivel consultar o Keycloak para recuperacao de senha.");
                return;
            }
        }
        tokenRepository.invalidarDoUsuario(u);
        String codigo = TokenRecuperacaoUtil.gerar();
        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setToken(TokenRecuperacaoUtil.hash(codigo));
        token.setEstadoConta(TokenRecuperacaoUtil.estado(u));
        token.setUsuario(u);
        token.setExpiraEm(agora.plusMinutes(VALIDADE_MINUTOS));
        tokenRepository.persistAndFlush(token);
        try {
            mailer.send(Mail.withText(u.getEmail(), "Veu de Vinil - Recuperacao de senha",
                    "Seu codigo de recuperacao (valido por 15 minutos):\n\n" + codigo
                    + "\n\nUse o codigo para redefinir sua senha. Se nao solicitou, ignore esta mensagem."));
        } catch (RuntimeException e) {
            // Nao exponha codigo, email ou detalhes de SMTP nos logs/resposta.
            token.setUtilizado(true);
            LOG.warn("Falha no envio de email de recuperacao de senha.");
        }
    }

    @Override
    @Transactional
    public void redefinir(RedefinirSenhaDTO dto) {
        LOG.debug("RecuperacaoSenhaServiceImpl.redefinir: processando operacao");
        if (dto == null || dto.token() == null || !dto.token().matches("[A-Za-z0-9_-]{43}")
                || dto.novaSenha() == null || dto.novaSenha().isBlank()
                || dto.novaSenha().length() < 6 || dto.novaSenha().length() > 60) {
            throw new BadRequestException("Token ou nova senha invalidos.");
        }
        TokenRecuperacaoSenha token = tokenRepository.findByToken(TokenRecuperacaoUtil.hash(dto.token()));
        if (token == null) throw invalido();
        Usuario u = token.getUsuario();
        usuarioRepository.getEntityManager().refresh(u, LockModeType.PESSIMISTIC_WRITE);
        // Releitura apos bloquear a conta evita reutilizacao concorrente do mesmo token.
        tokenRepository.getEntityManager().refresh(token, LockModeType.PESSIMISTIC_WRITE);
        if (!Boolean.FALSE.equals(token.getUtilizado()) || !token.getExpiraEm().isAfter(LocalDateTime.now(ZoneOffset.UTC))
                || !Boolean.TRUE.equals(u.getAtivo()) || u.getKeycloakId() == null || u.getKeycloakId().isBlank()
                || !Objects.equals(token.getEstadoConta(), TokenRecuperacaoUtil.estado(u))) {
            throw invalido();
        }
        u.setSenha(SenhaUtil.hash(dto.novaSenha()));
        token.setUtilizado(true);
        usuarioRepository.flush();
        keycloakService.atualizarSenha(u.getKeycloakId(), dto.novaSenha());
    }

    private BadRequestException invalido() {
        return new BadRequestException("Token invalido, expirado ou ja utilizado.");
    }
}
