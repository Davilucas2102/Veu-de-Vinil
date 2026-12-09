package br.unitins.tp1.service;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.ForbiddenException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock KeycloakService keycloakService;
    @Mock UsuarioRepository usuarioRepository;
    @InjectMocks AuthServiceImpl service;
    private final LoginDTO dto = new LoginDTO("conta@example.com", "senha123");

    private void preparar(Perfil perfil) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setEmail(dto.email());
        u.setPerfil(perfil);
        u.setAtivo(true);
        u.setKeycloakId("subject");
        when(usuarioRepository.findByEmail(dto.email())).thenReturn(u);
        when(keycloakService.autenticar(dto.email(), dto.senha()))
            .thenReturn(new KeycloakService.KeycloakToken("access", "refresh", "Bearer", 300L));
    }

    @Test void clienteNaoPodeLogarComoAdmin() {
        preparar(Perfil.CLIENTE);
        assertThrows(ForbiddenException.class, () -> service.loginPorPerfil(dto, Perfil.ADMIN));
    }
    @Test void adminNaoPodeLogarComoCliente() {
        preparar(Perfil.ADMIN);
        assertThrows(ForbiddenException.class, () -> service.loginPorPerfil(dto, Perfil.CLIENTE));
    }
    @Test void clienteRecebeTokenSomenteNoPerfilCorreto() {
        preparar(Perfil.CLIENTE);
        var resposta = service.loginPorPerfil(dto, Perfil.CLIENTE);
        assertEquals(Perfil.CLIENTE, resposta.usuario().perfil());
        assertEquals("access", resposta.accessToken());
    }
    @Test void adminRecebeTokenNoPerfilCorreto() {
        preparar(Perfil.ADMIN);
        assertEquals(Perfil.ADMIN, service.loginPorPerfil(dto, Perfil.ADMIN).usuario().perfil());
    }
}
