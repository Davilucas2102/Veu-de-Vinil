package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import br.unitins.tp1.dto.VersaoEspecialVinilDTO;
import br.unitins.tp1.dto.VinilResponseDTO;
import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.service.VersaoEspecialVinilService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class VersaoEspecialVinilResourceTest {
    @Mock VersaoEspecialVinilService service;
    @InjectMocks VersaoEspecialVinilResource resource;

    private VersaoEspecialVinilDTO dto() {
        return new VersaoEspecialVinilDTO("Pop 2 Edição Limitada", 2017, new BigDecimal("149.90"),
                "Edição especial", "1234567890123", StatusVinil.DISPONIVEL, 5, 3L, 2L,
                List.of(1L), new InformacaoFisicaVinilDTO(false, CorDisco.PRETO, true, false, "180g", "12 polegadas"),
                "Edição limitada", "Pôster", 4L);
    }

    @Test void listarRetornaVersoesEspeciaisComoDto() {
        when(service.findAll()).thenReturn(List.of(ResourceTestData.versaoEspecial()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        VinilResponseDTO item = (VinilResponseDTO) ((List<?>) response.getEntity()).get(0);
        assertTrue(item.versaoEspecial());
        assertEquals("Edição limitada", item.tipoEdicao());
        verify(service).findAll();
    }

    @Test void buscarRetornaVersaoEspecialPorId() {
        when(service.findById(5L)).thenReturn(ResourceTestData.versaoEspecial());
        Response response = resource.buscar(5L);
        assertEquals(200, response.getStatus());
        VinilResponseDTO item = (VinilResponseDTO) response.getEntity();
        assertTrue(item.versaoEspecial());
        assertEquals("Pôster", item.itemExtra());
        verify(service).findById(5L);
    }

    @Test void inserirRetornaCreatedEMapeiaVersaoEspecial() {
        when(service.create(any(VersaoEspecialVinilDTO.class))).thenReturn(ResourceTestData.versaoEspecial());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        assertTrue(((VinilResponseDTO) response.getEntity()).versaoEspecial());
        verify(service).create(any(VersaoEspecialVinilDTO.class));
    }

    @Test void atualizarRetornaNoContent() {
        assertEquals(204, resource.atualizar(5L, dto()).getStatus());
        verify(service).update(5L, dto());
    }

    @Test void excluirRetornaNoContent() {
        assertEquals(204, resource.excluir(5L).getStatus());
        verify(service).delete(5L);
    }
}
