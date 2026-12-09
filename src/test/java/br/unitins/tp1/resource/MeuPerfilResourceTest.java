package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.unitins.tp1.dto.ClienteEcommerceResponseDTO;
import br.unitins.tp1.dto.MeuPerfilUpdateDTO;
import br.unitins.tp1.service.MeuPerfilService;
import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MeuPerfilResourceTest {
    @Mock MeuPerfilService service;
    @InjectMocks MeuPerfilResource resource;

    private final ClienteEcommerceResponseDTO resposta = new ClienteEcommerceResponseDTO(1L, "Maria Silva",
            "maria@example.com", null, null, null, false, 0L);

    @Test void consultaPerfil() {
        when(service.consultar()).thenReturn(resposta);
        var response = resource.consultar();
        assertEquals(200, response.getStatus());
        assertEquals(resposta, response.getEntity());
        verify(service).consultar();
    }

    @Test void atualizaPerfil() {
        var dto = new MeuPerfilUpdateDTO("Maria Silva", "maria@example.com", null, null, null);
        when(service.atualizar(dto)).thenReturn(resposta);
        var response = resource.atualizar(dto);
        assertEquals(200, response.getStatus());
        assertEquals(resposta, response.getEntity());
        verify(service).atualizar(dto);
    }

    @Test void recursoRestritoAoPerfilCliente() {
        assertArrayEquals(new String[]{"CLIENTE"}, MeuPerfilResource.class.getAnnotation(RolesAllowed.class).value());
    }
}
