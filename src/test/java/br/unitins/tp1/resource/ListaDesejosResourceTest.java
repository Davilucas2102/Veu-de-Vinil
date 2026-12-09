package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import br.unitins.tp1.service.ListaDesejosService;
import jakarta.annotation.security.RolesAllowed;

@ExtendWith(MockitoExtension.class)
class ListaDesejosResourceTest {
    @Mock ListaDesejosService service;
    @InjectMocks ListaDesejosResource resource;

    @Test void listar() {
        when(service.listar()).thenReturn(List.of());
        assertEquals(200, resource.listar().getStatus());
    }
    @Test void adicionar() {
        assertEquals(204, resource.adicionar(10L).getStatus());
        verify(service).adicionar(10L);
    }
    @Test void remover() {
        assertEquals(204, resource.remover(10L).getStatus());
        verify(service).remover(10L);
    }
    @Test void recursoRestritoAoPerfilCliente() {
        assertArrayEquals(new String[]{"CLIENTE"}, ListaDesejosResource.class.getAnnotation(RolesAllowed.class).value());
    }
}
