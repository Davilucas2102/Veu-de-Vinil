package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.container.ResourceInfo;
import org.junit.jupiter.api.Test;

class AdminVinculoFilterTest {
    @Test void rejeitaRoleAntigaQuandoPerfilLocalVirouCliente() throws Exception {
        AdminVinculoFilter filtro = new AdminVinculoFilter();
        filtro.recurso = mock(ResourceInfo.class);
        filtro.autenticado = mock(UsuarioAutenticadoService.class);
        doReturn(UsuarioResource.class).when(filtro.recurso).getResourceClass();
        when(filtro.recurso.getResourceMethod()).thenReturn(UsuarioResource.class.getMethod("listar"));
        Usuario usuario = new Usuario();
        usuario.setPerfil(Perfil.CLIENTE);
        when(filtro.autenticado.getUsuarioLogado()).thenReturn(usuario);
        assertThrows(ForbiddenException.class, () -> filtro.filter(null));
        usuario.setPerfil(Perfil.ADMIN);
        assertDoesNotThrow(() -> filtro.filter(null));
    }
    @Test void consultasAdministrativasTambemConferemPerfilLocal() throws Exception {
        for (Class<?> classe : java.util.List.of(CantorResource.class, EstiloMusicalResource.class, MusicaResource.class)) {
            AdminVinculoFilter filtro = new AdminVinculoFilter();
            filtro.recurso = mock(ResourceInfo.class);
            filtro.autenticado = mock(UsuarioAutenticadoService.class);
            doReturn(classe).when(filtro.recurso).getResourceClass();
            when(filtro.recurso.getResourceMethod()).thenReturn(classe.getMethod("listar"));
            Usuario usuario = new Usuario();
            usuario.setPerfil(Perfil.CLIENTE);
            when(filtro.autenticado.getUsuarioLogado()).thenReturn(usuario);
            assertThrows(ForbiddenException.class, () -> filtro.filter(null));
            usuario.setPerfil(Perfil.ADMIN);
            assertDoesNotThrow(() -> filtro.filter(null));
        }
    }

    @Test void vitrinePublicaNaoConsultaUsuarioAdministrativo() throws Exception {
        AdminVinculoFilter filtro = new AdminVinculoFilter();
        filtro.recurso = mock(ResourceInfo.class);
        filtro.autenticado = mock(UsuarioAutenticadoService.class);
        doReturn(EcommerceResource.class).when(filtro.recurso).getResourceClass();
        when(filtro.recurso.getResourceMethod()).thenReturn(EcommerceResource.class.getMethod("listar", String.class));
        assertDoesNotThrow(() -> filtro.filter(null));
        verifyNoInteractions(filtro.autenticado);
    }
}
