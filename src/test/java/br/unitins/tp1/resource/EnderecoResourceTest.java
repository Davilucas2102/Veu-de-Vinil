package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.service.EnderecoService;
import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnderecoResourceTest {
    @Mock EnderecoService service;
    @InjectMocks EnderecoResource resource;

    @Test void retornaEnderecos() {
        var lista = List.of(new EnderecoResponseDTO(1L, "77000-000", "Rua A", "10", null, "Centro", "Palmas", "TO", true));
        when(service.listarDoClienteLogado()).thenReturn(lista);
        var resposta = resource.listar();
        assertEquals(200, resposta.getStatus());
        assertEquals(lista, resposta.getEntity());
        verify(service).listarDoClienteLogado();
    }

    @Test void recursoRestritoAoPerfilCliente() {
        assertArrayEquals(new String[]{"CLIENTE"}, EnderecoResource.class.getAnnotation(RolesAllowed.class).value());
    }
}
