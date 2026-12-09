package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
//import static org.mockito.ArgumentMatchers.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.repository.TokenRecuperacaoSenhaRepository;
import br.unitins.tp1.util.SenhaUtil;
import br.unitins.tp1.util.TokenRecuperacaoUtil;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecuperacaoSenhaServiceTest {
    @Mock UsuarioRepository usuarioRepository;
    @Mock TokenRecuperacaoSenhaRepository tokenRepository;
    @Mock KeycloakService keycloakService;
    @Mock Mailer mailer;
    @Mock EntityManager em;
    @InjectMocks RecuperacaoSenhaServiceImpl service;

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setEmail("cliente@exemplo.com");
        u.setKeycloakId("subject-1");
        u.setSenha("hash-antigo");
        return u;
    }

    @Test void emailInexistenteNaoEnviaCodigo() {
        service.solicitar(new EsqueciSenhaDTO("inexistente@exemplo.com"));
        verifyNoInteractions(mailer, tokenRepository, keycloakService);
    }

    @Test void geraCodigoEnviaPorEmailEGuardaApenasHash() {
        Usuario u = usuario();
        when(usuarioRepository.findByEmail(u.getEmail())).thenReturn(u);
        when(usuarioRepository.getEntityManager()).thenReturn(em);
        service.solicitar(new EsqueciSenhaDTO(u.getEmail()));
        var captor = ArgumentCaptor.forClass(TokenRecuperacaoSenha.class);
        verify(tokenRepository).persistAndFlush(captor.capture());
        var carta = ArgumentCaptor.forClass(Mail[].class);
        verify(mailer).send(carta.capture());
        Mail mail = carta.getValue()[0];
        String codigo = mail.getText().split("\\n\\n")[1];
        assertTrue(codigo.matches("[A-Za-z0-9_-]{43}"));
        assertEquals(TokenRecuperacaoUtil.hash(codigo), captor.getValue().getToken());
        assertNotEquals(codigo, captor.getValue().getToken());
        assertEquals(u, captor.getValue().getUsuario());
        assertTrue(captor.getValue().getExpiraEm().isAfter(LocalDateTime.now(ZoneOffset.UTC).plusMinutes(14)));
        verify(tokenRepository).invalidarDoUsuario(u);
    }

    private TokenRecuperacaoSenha preparar(String codigo) {
        Usuario u = usuario();
        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(u);
        token.setToken(TokenRecuperacaoUtil.hash(codigo));
        token.setEstadoConta(TokenRecuperacaoUtil.estado(u));
        token.setExpiraEm(LocalDateTime.now(ZoneOffset.UTC).plusMinutes(10));
        when(tokenRepository.findByToken(token.getToken())).thenReturn(token);
        when(usuarioRepository.getEntityManager()).thenReturn(em);
        when(tokenRepository.getEntityManager()).thenReturn(em);
        return token;
    }

    @Test void redefineApenasContaDoTokenEConsomeCodigo() {
        String codigo = TokenRecuperacaoUtil.gerar();
        var token = preparar(codigo);
        service.redefinir(new RedefinirSenhaDTO(codigo, "nova123"));
        assertTrue(token.getUtilizado());
        assertTrue(SenhaUtil.verificar("nova123", token.getUsuario().getSenha()));
        verify(keycloakService).atualizarSenha("subject-1", "nova123");
        assertThrows(BadRequestException.class, () -> service.redefinir(new RedefinirSenhaDTO(codigo, "outra123")));
        verify(keycloakService, times(1)).atualizarSenha(anyString(), anyString());
    }

    @Test void rejeitaTokenExpirado() {
        String codigo = TokenRecuperacaoUtil.gerar();
        var token = preparar(codigo);
        token.setExpiraEm(LocalDateTime.now(ZoneOffset.UTC).minusSeconds(1));
        assertThrows(BadRequestException.class, () -> service.redefinir(new RedefinirSenhaDTO(codigo, "nova123")));
        verifyNoInteractions(keycloakService);
    }

    @Test void rejeitaTokenAposAlteracaoDeEmail() {
        String codigo = TokenRecuperacaoUtil.gerar();
        var token = preparar(codigo);
        token.getUsuario().setEmail("novo@exemplo.com");
        assertThrows(BadRequestException.class, () -> service.redefinir(new RedefinirSenhaDTO(codigo, "nova123")));
        verifyNoInteractions(keycloakService);
    }

    @Test void rejeitaTokenInexistente() {
        assertThrows(BadRequestException.class, () -> service.redefinir(new RedefinirSenhaDTO(TokenRecuperacaoUtil.gerar(), "nova123")));
        verifyNoInteractions(keycloakService, usuarioRepository);
    }

    @Test void propagaFalhaKeycloakParaRollbackDaTransacao() {
        String codigo = TokenRecuperacaoUtil.gerar();
        preparar(codigo);
        doThrow(new ServiceUnavailableException()).when(keycloakService).atualizarSenha("subject-1", "nova123");
        assertThrows(ServiceUnavailableException.class, () -> service.redefinir(new RedefinirSenhaDTO(codigo, "nova123")));
    }
}
