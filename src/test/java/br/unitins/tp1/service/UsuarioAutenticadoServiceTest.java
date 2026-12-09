package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;

@ExtendWith(MockitoExtension.class)
class UsuarioAutenticadoServiceTest {
    @Mock SecurityIdentity securityIdentity;
    @Mock JsonWebToken jwt;
    @Mock UsuarioRepository usuarioRepository;
    @Mock ClienteRepository clienteRepository;
    @InjectMocks UsuarioAutenticadoService service;

    @Test void identificaClientePeloSubject() {
        Usuario usuario = new Usuario();
        usuario.setId(7L);
        Cliente cliente = new Cliente();
        when(jwt.getSubject()).thenReturn("subject-cliente");
        when(usuarioRepository.findByKeycloakId("subject-cliente")).thenReturn(usuario);
        when(clienteRepository.findByUsuarioId(7L)).thenReturn(cliente);
        assertSame(cliente, service.getClienteLogado());
        verify(usuarioRepository, never()).findByEmail(anyString());
    }

    @Test void rejeitaSubjectSemVinculo() {
        when(jwt.getSubject()).thenReturn("subject-desconhecido");
        assertThrows(ForbiddenException.class, service::getClienteLogado);
        verify(usuarioRepository, never()).findByEmail(anyString());
        verifyNoInteractions(clienteRepository);
    }

    @Test void rejeitaAdministrador() {
        Usuario usuario = new Usuario();
        usuario.setPerfil(Perfil.ADMIN);
        when(jwt.getSubject()).thenReturn("subject-admin");
        when(usuarioRepository.findByKeycloakId("subject-admin")).thenReturn(usuario);
        assertThrows(ForbiddenException.class, service::getClienteLogado);
        verifyNoInteractions(clienteRepository);
    }

    @Test void rejeitaAnonimo() {
        when(securityIdentity.isAnonymous()).thenReturn(true);
        assertEquals(401, assertThrows(WebApplicationException.class, service::getClienteLogado).getResponse().getStatus());
        verifyNoInteractions(usuarioRepository, clienteRepository);
    }
    @Test void usuarioSemSubjectNaoPodeUsarEmailComoAlternativa() {
        when(jwt.getSubject()).thenReturn("subject-desconhecido");
        assertThrows(jakarta.ws.rs.NotFoundException.class, service::getUsuarioLogado);
        verify(usuarioRepository, never()).findByEmail(anyString());
    }
}
