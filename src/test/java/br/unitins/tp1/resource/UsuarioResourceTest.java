package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.service.UsuarioService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class UsuarioResourceTest {

    @Mock
    UsuarioService service;

    @InjectMocks
    UsuarioResource resource;

    private UsuarioDTO dto() {
        return new UsuarioDTO("Administrador", "admin@veudevinil.com", "senha123",
                "Administrador", Perfil.ADMIN, true);
    }

    private UsuarioUpdateDTO updateDto() {
        return new UsuarioUpdateDTO("Administrador", "admin@veudevinil.com",
                "Administrador", Perfil.ADMIN, false);
    }

    @Test
    void listarRetornaUsuariosSemExporSenha() {
        when(service.findAll()).thenReturn(List.of(ResourceTestData.usuario()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        UsuarioResponseDTO item = (UsuarioResponseDTO) ((List<?>) response.getEntity()).get(0);
        assertEquals("Administrador", item.nome());
        assertEquals("admin@veudevinil.com", item.email());
        assertEquals(Perfil.ADMIN, item.perfil());
        verify(service).findAll();
    }

    @Test
    void buscarRetornaUsuarioSemExporSenha() {
        when(service.findById(2L)).thenReturn(ResourceTestData.usuario());
        Response response = resource.buscar(2L);
        assertEquals(200, response.getStatus());
        UsuarioResponseDTO item = (UsuarioResponseDTO) response.getEntity();
        assertEquals("Administrador", item.nome());
        assertEquals(true, item.ativo());
        verify(service).findById(2L);
    }

    @Test
    void inserirRetornaCreatedSemExporSenha() {
        when(service.create(any(UsuarioDTO.class))).thenReturn(ResourceTestData.usuario());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        assertFalse(response.getEntity().toString().contains("senha123"));
        verify(service).create(any(UsuarioDTO.class));
    }

    @Test
    void atualizarRetornaNoContent() {
        Response response = resource.atualizar(2L, updateDto());
        assertEquals(204, response.getStatus());
        verify(service).update(eq(2L), any(UsuarioUpdateDTO.class));
    }

    @Test
    void excluirRetornaNoContent() {
        assertEquals(204, resource.excluir(2L).getStatus());
        verify(service).delete(2L);
    }
}
