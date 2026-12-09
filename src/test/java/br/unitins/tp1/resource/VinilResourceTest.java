package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.InformacaoFisicaVinilDTO;
import br.unitins.tp1.dto.VinilDTO;
import br.unitins.tp1.dto.VinilResponseDTO;
import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.service.VinilService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class VinilResourceTest {
    @Mock VinilService service;
    @InjectMocks VinilResource resource;

    private VinilDTO dto() {
        return new VinilDTO("Pop 2", 2017, new BigDecimal("99.90"), "Álbum de pop eletrônico",
                "1234567890123", StatusVinil.DISPONIVEL, 10, 3L, 2L, List.of(1L),
                new InformacaoFisicaVinilDTO(false, CorDisco.PRETO, true, false, "180g", "12 polegadas"));
    }

    @Test void listarRetornaVinilResponseDto() {
        when(service.findAll()).thenReturn(List.of(ResourceTestData.vinil()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        VinilResponseDTO item = (VinilResponseDTO) ((List<?>) response.getEntity()).get(0);
        assertEquals("Pop 2", item.titulo());
        assertEquals("Pop", item.estiloMusical());
        verify(service).findAll();
    }

    @Test void buscarRetornaVinilPorId() {
        when(service.findById(4L)).thenReturn(ResourceTestData.vinil());
        Response response = resource.buscar(4L);
        assertEquals(200, response.getStatus());
        assertEquals(Long.valueOf(4L), ((VinilResponseDTO) response.getEntity()).id());
        verify(service).findById(4L);
    }

    @Test void porTituloRetornaListaEncontrada() {
        when(service.findByTitulo("Pop")).thenReturn(List.of(ResourceTestData.vinil()));
        Response response = resource.porTitulo("Pop");
        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByTitulo("Pop");
    }

    @Test void porTituloSemParametroLancaBadRequest() {
        assertThrows(BadRequestException.class, () -> resource.porTitulo(null));
        assertThrows(BadRequestException.class, () -> resource.porTitulo("  "));
    }

    @Test void porCantorRetornaListaEncontrada() {
        when(service.findByCantor(1L)).thenReturn(List.of(ResourceTestData.vinil()));
        Response response = resource.porCantor(1L);
        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByCantor(1L);
    }

    @Test void porEstiloRetornaListaEncontrada() {
        when(service.findByEstiloMusical(3L)).thenReturn(List.of(ResourceTestData.vinil()));
        Response response = resource.porEstilo(3L);
        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByEstiloMusical(3L);
    }

    @Test void inserirRetornaCreated() {
        when(service.create(any(VinilDTO.class))).thenReturn(ResourceTestData.vinil());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        assertEquals("Pop 2", ((VinilResponseDTO) response.getEntity()).titulo());
        verify(service).create(any(VinilDTO.class));
    }

    @Test void atualizarRetornaNoContent() {
        assertEquals(204, resource.atualizar(4L, dto()).getStatus());
        verify(service).update(4L, dto());
    }

    @Test void excluirRetornaNoContent() {
        assertEquals(204, resource.excluir(4L).getStatus());
        verify(service).delete(4L);
    }
}
