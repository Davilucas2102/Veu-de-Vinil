package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.unitins.tp1.dto.AlteracaoSenhaDTO;
import br.unitins.tp1.service.AlteracaoSenhaService;
import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AlteracaoSenhaResourceTest {
    @Mock AlteracaoSenhaService service;
    @InjectMocks AlteracaoSenhaResource resource;
    @Test void retorna204() {
        var dto = new AlteracaoSenhaDTO("antiga123", "nova123");
        assertEquals(204, resource.alterar(dto).getStatus());
        verify(service).alterar(dto);
    }
    @Test void exigePerfilCliente() {
        assertArrayEquals(new String[]{"CLIENTE"}, AlteracaoSenhaResource.class.getAnnotation(RolesAllowed.class).value());
    }
}
