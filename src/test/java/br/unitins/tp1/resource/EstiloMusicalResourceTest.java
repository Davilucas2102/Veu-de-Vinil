package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import br.unitins.tp1.dto.EstiloMusicalDTO;
import br.unitins.tp1.dto.EstiloMusicalResponseDTO;
import br.unitins.tp1.service.EstiloMusicalService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class EstiloMusicalResourceTest {

    @Mock
    EstiloMusicalService service;

    @InjectMocks
    EstiloMusicalResource resource;

    private EstiloMusicalDTO dto() {
        return new EstiloMusicalDTO("Pop", "Pop contemporâneo");
    }

    @Test
    void listarRetornaStatusOk() {
        when(service.findAll()).thenReturn(List.of(ResourceTestData.estilo()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        List<?> lista = (List<?>) response.getEntity();
        assertEquals(1, lista.size());
        assertEquals("Pop", ((EstiloMusicalResponseDTO) lista.get(0)).nome());
        verify(service).findAll();
    }

    @Test
    void buscarRetornaEstiloEncontrado() {
        when(service.findById(3L)).thenReturn(ResourceTestData.estilo());
        Response response = resource.buscar(3L);
        assertEquals(200, response.getStatus());
        assertEquals("Pop", ((EstiloMusicalResponseDTO) response.getEntity()).nome());
        verify(service).findById(3L);
    }

    @Test
    void inserirRetornaCreated() {
        when(service.create(any(EstiloMusicalDTO.class))).thenReturn(ResourceTestData.estilo());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        assertEquals("Pop", ((EstiloMusicalResponseDTO) response.getEntity()).nome());
        verify(service).create(any(EstiloMusicalDTO.class));
    }

    @Test
    void atualizarRetornaNoContent() {
        assertEquals(204, resource.atualizar(3L, dto()).getStatus());
        verify(service).update(eq(3L), any(EstiloMusicalDTO.class));
    }

    @Test
    void excluirRetornaNoContent() {
        assertEquals(204, resource.excluir(3L).getStatus());
        verify(service).delete(3L);
    }
}
