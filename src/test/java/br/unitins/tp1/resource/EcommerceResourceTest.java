package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.VinilEcommerceResponseDTO;
import br.unitins.tp1.dto.VinilDetalheEcommerceResponseDTO;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.service.VinilService;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.NotFoundException;

@ExtendWith(MockitoExtension.class)
class EcommerceResourceTest {

    @Mock
    VinilService service;

    @InjectMocks
    EcommerceResource resource;

    @Test
    void listarVitrineRetornaDtoDeEcommerce() {
        Vinil vinil = ResourceTestData.vinil();
        when(service.findDisponiveis(null)).thenReturn(List.of(vinil));

        Response response = resource.listar(null);

        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        var dto = (VinilEcommerceResponseDTO) ((List<?>) response.getEntity()).get(0);
        assertEquals("Pop 2", dto.titulo());
        assertEquals(new br.unitins.tp1.dto.CantorEcommerceResponseDTO("Charli XCX",
                br.unitins.tp1.model.TipoArtista.SOLO, "Reino Unido"), dto.cantores().get(0));
        verify(service).findDisponiveis(null);
    }

    @Test
    void listarVitrineEncaminhaFiltroDeTitulo() {
        when(service.findDisponiveis("Pop")).thenReturn(List.of());

        Response response = resource.listar("Pop");

        assertEquals(200, response.getStatus());
        assertEquals(0, ((List<?>) response.getEntity()).size());
        verify(service).findDisponiveis("Pop");
    }

    @Test
    void buscarPorIdRetornaDtoDeDetalhes() {
        VinilDetalheEcommerceResponseDTO dto = VinilDetalheEcommerceResponseDTO.fromEntity(ResourceTestData.vinil());
        when(service.findDetalheEcommerce(4L)).thenReturn(dto);

        Response response = resource.buscarPorId(4L);

        assertEquals(200, response.getStatus());
        assertEquals(dto, response.getEntity());
        verify(service).findDetalheEcommerce(4L);
    }

    @Test
    void buscarPorIdInexistentePropagaNotFound() {
        when(service.findDetalheEcommerce(999L)).thenThrow(new NotFoundException("Vinil nao encontrado ou indisponivel."));

        NotFoundException erro = assertThrows(NotFoundException.class, () -> resource.buscarPorId(999L));

        assertEquals(404, erro.getResponse().getStatus());
        verify(service).findDetalheEcommerce(999L);
    }
    @Test
    void filtrarRetornaDtoComCor() {
        var tipo = br.unitins.tp1.model.TipoFiltroVinil.COR;
        when(service.filtrarDisponiveis(tipo, "PRETO")).thenReturn(List.of(ResourceTestData.vinil()));
        Response response = resource.filtrar(tipo, "PRETO");
        assertEquals(200, response.getStatus());
        var dto = (VinilEcommerceResponseDTO) ((List<?>) response.getEntity()).get(0);
        assertEquals(br.unitins.tp1.model.CorDisco.PRETO, dto.corDisco());
    }

    @Test
    void filtrosRetornaOpcoes() {
        var tipo = br.unitins.tp1.model.TipoFiltroVinil.GENERO;
        when(service.listarOpcoesFiltro(tipo)).thenReturn(List.of("Pop"));
        assertEquals(List.of("Pop"), resource.filtros(tipo).getEntity());
    }
}
