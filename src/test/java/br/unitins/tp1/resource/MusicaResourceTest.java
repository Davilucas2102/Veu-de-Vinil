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

import br.unitins.tp1.dto.MusicaDTO;
import br.unitins.tp1.dto.MusicaResponseDTO;
import br.unitins.tp1.model.Musica;
import br.unitins.tp1.service.MusicaService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class MusicaResourceTest {

    @Mock
    MusicaService service;

    @InjectMocks
    MusicaResource resource;

    private MusicaDTO dto() {
        return new MusicaDTO("Track 1", 1, 210, 4L);
    }

    private Musica musica() {
        Musica x = new Musica();
        x.setId(10L);
        x.setTitulo("Track 1");
        x.setFaixa(1);
        x.setDuracao(210);
        x.setVinil(ResourceTestData.vinil());
        return x;
    }

    @Test
    void listarRetornaMusicasComStatusOk() {
        when(service.findAll()).thenReturn(List.of(musica()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        List<?> lista = (List<?>) response.getEntity();
        assertEquals(1, lista.size());
        assertEquals("Track 1", ((MusicaResponseDTO) lista.get(0)).titulo());
        verify(service).findAll();
    }

    @Test
    void buscarRetornaMusicaPorId() {
        when(service.findById(10L)).thenReturn(musica());
        Response response = resource.buscar(10L);
        assertEquals(200, response.getStatus());
        assertEquals("Track 1", ((MusicaResponseDTO) response.getEntity()).titulo());
        verify(service).findById(10L);
    }

    @Test
    void porVinilRetornaMusicasDoVinil() {
        when(service.findByVinil(4L)).thenReturn(List.of(musica()));
        Response response = resource.porVinil(4L);
        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByVinil(4L);
    }

    @Test
    void inserirRetornaCreated() {
        when(service.create(any(MusicaDTO.class))).thenReturn(musica());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        MusicaResponseDTO salva = (MusicaResponseDTO) response.getEntity();
        assertEquals("Track 1", salva.titulo());
        verify(service).create(any(MusicaDTO.class));
    }

    @Test
    void atualizarRetornaNoContent() {
        Response response = resource.atualizar(10L, dto());
        assertEquals(204, response.getStatus());
        verify(service).update(eq(10L), any(MusicaDTO.class));
    }

    @Test
    void excluirRetornaNoContent() {
        assertEquals(204, resource.excluir(10L).getStatus());
        verify(service).delete(10L);
    }
}
