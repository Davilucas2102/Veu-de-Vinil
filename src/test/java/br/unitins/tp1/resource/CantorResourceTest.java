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

import br.unitins.tp1.dto.CantorDTO;
import br.unitins.tp1.dto.CantorResponseDTO;
import br.unitins.tp1.model.TipoArtista;
import br.unitins.tp1.service.CantorService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class CantorResourceTest {

    @Mock
    CantorService service;

    @InjectMocks
    CantorResource resource;

    private CantorDTO dto() {
        return new CantorDTO("Charli XCX", TipoArtista.SOLO, "Reino Unido");
    }

    @Test
    void listarRetornaListaComStatusOk() {
        when(service.findAll()).thenReturn(List.of(ResourceTestData.cantor()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        List<?> lista = (List<?>) response.getEntity();
        assertEquals(1, lista.size());
        assertEquals("Charli XCX", ((CantorResponseDTO) lista.get(0)).nome());
        verify(service).findAll();
    }

    @Test
    void buscarPorIdRetornaStatusOk() {
        when(service.findById(1L)).thenReturn(ResourceTestData.cantor());
        Response response = resource.buscar(1L);
        assertEquals(200, response.getStatus());
        assertEquals("Charli XCX", ((CantorResponseDTO) response.getEntity()).nome());
        verify(service).findById(1L);
    }

    @Test
    void inserirRetornaCreatedEEncaminhaDto() {
        when(service.create(any(CantorDTO.class))).thenReturn(ResourceTestData.cantor());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        CantorResponseDTO salvo = (CantorResponseDTO) response.getEntity();
        assertEquals("Charli XCX", salvo.nome());
        assertEquals(TipoArtista.SOLO, salvo.tipo());
        verify(service).create(any(CantorDTO.class));
    }

    @Test
    void atualizarRetornaNoContent() {
        Response response = resource.atualizar(1L, dto());
        assertEquals(204, response.getStatus());
        verify(service).update(eq(1L), any(CantorDTO.class));
    }

    @Test
    void excluirRetornaNoContent() {
        Response response = resource.excluir(1L);
        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }
}
