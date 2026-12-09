package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.unitins.tp1.dto.AlteracaoSenhaDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.util.SenhaUtil;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlteracaoSenhaServiceTest {
    @Mock UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock UsuarioRepository usuarioRepository;
    @Mock KeycloakService keycloakService;
    @Mock EntityManager em;
    @InjectMocks AlteracaoSenhaServiceImpl service;

    private Usuario preparar() {
        Usuario u = new Usuario();
        u.setEmail("cliente@example.com");
        u.setKeycloakId("subject-1");
        u.setSenha("hash-antigo");
        Cliente c = new Cliente(); c.setUsuario(u);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(c);
        when(usuarioRepository.getEntityManager()).thenReturn(em);
        return u;
    }
    @Test void alteraSomenteContaAutenticada() {
        Usuario u = preparar();
        service.alterar(new AlteracaoSenhaDTO("antiga123", "nova123"));
        assertTrue(SenhaUtil.verificar("nova123", u.getSenha()));
        assertNotEquals("nova123", u.getSenha());
        var ordem = inOrder(keycloakService, usuarioRepository);
        ordem.verify(keycloakService).autenticar("cliente@example.com", "antiga123");
        ordem.verify(usuarioRepository).flush();
        ordem.verify(keycloakService).atualizarSenha("subject-1", "nova123");
    }
    @Test void rejeitaSenhaAtualIncorreta() {
        Usuario u = preparar();
        when(keycloakService.autenticar("cliente@example.com", "errada123"))
                .thenThrow(new WebApplicationException(401));
        assertThrows(WebApplicationException.class, () -> service.alterar(new AlteracaoSenhaDTO("errada123", "nova123")));
        assertEquals("hash-antigo", u.getSenha());
        verify(keycloakService, never()).atualizarSenha(anyString(), anyString());
        verify(usuarioRepository, never()).flush();
    }
    @Test void rejeitaSenhaIgual() {
        assertThrows(BadRequestException.class, () -> service.alterar(new AlteracaoSenhaDTO("antiga123", "antiga123")));
        verifyNoInteractions(usuarioAutenticadoService, usuarioRepository, keycloakService);
    }
    @Test void rejeitaSenhaCurta() {
        assertThrows(BadRequestException.class, () -> service.alterar(new AlteracaoSenhaDTO("antiga123", "123")));
        verifyNoInteractions(usuarioAutenticadoService, usuarioRepository, keycloakService);
    }
}
