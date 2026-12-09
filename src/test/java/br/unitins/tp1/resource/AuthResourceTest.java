package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.LoginResponseDTO;
import br.unitins.tp1.dto.RefreshTokenDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.service.AuthService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class AuthResourceTest {

    @Mock
    AuthService authService;

    @Mock
    UsuarioAutenticadoService usuarioAutenticadoService;

    @InjectMocks
    AuthResource resource;

    private LoginResponseDTO loginResponse() {
        return new LoginResponseDTO(
                "jwt-access-token",
                "jwt-refresh-token",
                "Bearer",
                300L,
                UsuarioResponseDTO.fromEntity(ResourceTestData.usuario())
        );
    }

    @Test
    void loginAdminExigePerfilAdmin() {
        when(authService.loginPorPerfil(any(LoginDTO.class), any(Perfil.class))).thenReturn(loginResponse());
        Response response = resource.loginAdmin(new LoginDTO("admin@veudevinil.com", "123456"));
        assertEquals(200, response.getStatus());
        verify(authService).loginPorPerfil(any(LoginDTO.class), org.mockito.ArgumentMatchers.eq(Perfil.ADMIN));
    }

    @Test
    void loginClienteExigePerfilCliente() {
        when(authService.loginPorPerfil(any(LoginDTO.class), any(Perfil.class))).thenReturn(loginResponse());
        Response response = resource.loginCliente(new LoginDTO("cliente@exemplo.com", "123456"));
        assertEquals(200, response.getStatus());
        verify(authService).loginPorPerfil(any(LoginDTO.class), org.mockito.ArgumentMatchers.eq(Perfil.CLIENTE));
    }

    @Test
    void refreshRetornaNovoToken() {
        when(authService.refresh(any(RefreshTokenDTO.class))).thenReturn(loginResponse());
        Response response = resource.refresh(new RefreshTokenDTO("jwt-refresh-token"));
        assertEquals(200, response.getStatus());
        verify(authService).refresh(any(RefreshTokenDTO.class));
    }

    @Test
    void meRetornaUsuarioLogado() {
        when(usuarioAutenticadoService.getUsuarioLogado()).thenReturn(ResourceTestData.usuario());
        Response response = resource.me();
        assertEquals(200, response.getStatus());
        assertEquals("admin@veudevinil.com", ((UsuarioResponseDTO) response.getEntity()).email());
        verify(usuarioAutenticadoService).getUsuarioLogado();
    }

}
