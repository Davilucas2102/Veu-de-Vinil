package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.VinilDetalheEcommerceResponseDTO;
import br.unitins.tp1.model.Musica;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.VinilRepository;
import br.unitins.tp1.service.VinilServiceImpl;
import jakarta.ws.rs.NotFoundException;

@ExtendWith(MockitoExtension.class)
class VinilDetalheEcommerceServiceTest {
    @Mock VinilRepository repository;
    @Mock br.unitins.tp1.repository.VersaoEspecialVinilRepository versoesRepository;
    @InjectMocks VinilServiceImpl service;

    @Test
    void detalheIncluiMusicasECantores() {
        Vinil vinil = ResourceTestData.vinil();
        Musica musica = new Musica();
        musica.setId(1L);
        musica.setTitulo("Unlock It");
        musica.setFaixa(8);
        musica.setDuracao(233);
        vinil.adicionarMusica(musica);
        when(repository.findDisponivelById(4L)).thenReturn(vinil);

        VinilDetalheEcommerceResponseDTO dto = service.findDetalheEcommerce(4L);

        assertEquals(4L, dto.id());
        assertEquals("Pop 2", dto.titulo());
        assertEquals("Charli XCX", dto.cantores().get(0).nome());
        assertEquals(new br.unitins.tp1.dto.MusicaEcommerceResponseDTO("Unlock It", 8, 233), dto.musicas().get(0));
        assertEquals("180g", dto.informacaoFisica().gramatura());
        assertFalse(dto.versaoEspecial());
        verify(repository).findDisponivelById(4L);
    }

    @Test
    void detalheIncluiCamposDaVersaoEspecial() {
        when(repository.findDisponivelById(5L)).thenReturn(ResourceTestData.versaoEspecial());

        VinilDetalheEcommerceResponseDTO dto = service.findDetalheEcommerce(5L);

        assertTrue(dto.versaoEspecial());
        assertEquals("Edição limitada", dto.tipoEdicao());
        assertEquals("Pôster", dto.itemExtra());
    }

    @Test
    void vinilAusenteOuIndisponivelRetornaNotFound() {
        when(repository.findDisponivelById(999L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findDetalheEcommerce(999L));
        verify(repository).findDisponivelById(999L);
    }

    @Test
    void edicaoEspecialRetornaMesmoGrupoDoOriginal() {
        Vinil base = ResourceTestData.vinil();
        var especial = ResourceTestData.versaoEspecial();
        especial.setVinilBase(base);
        especial.setTitulo("Pop 2 - Especial");
        when(repository.findDisponivelById(5L)).thenReturn(especial);
        when(versoesRepository.findByVinilBase(4L)).thenReturn(java.util.List.of(especial));
        var dto = service.findDetalheEcommerce(5L);
        assertEquals(4L, dto.idVinilBase());
        assertEquals(java.util.List.of(4L, 5L), dto.versoes().stream().map(o -> o.id()).toList());
    }

    @Test
    void grupoNaoDuplicaAlbumEExibeVersaoEsgotada() {
        Vinil base = ResourceTestData.vinil();
        var especial = ResourceTestData.versaoEspecial();
        especial.setVinilBase(base);
        var esgotado = ResourceTestData.versaoEspecial();
        esgotado.setId(6L);
        esgotado.setVinilBase(base);
        esgotado.setEstoque(0);
        esgotado.setStatus(br.unitins.tp1.model.StatusVinil.ESGOTADO);
        when(repository.findDisponiveis()).thenReturn(java.util.List.of(base, especial));
        when(versoesRepository.findByVinilBase(4L)).thenReturn(java.util.List.of(especial, esgotado));
        var grupos = service.findGruposEcommerce("POP");
        assertEquals(1, grupos.size());
        assertEquals(3, grupos.get(0).versoes().size());
        assertFalse(grupos.get(0).versoes().get(2).selecionavel());
    }

    @Test
    void listaVersoesRejeitaIdInexistente() {
        when(repository.findById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> service.findVersoesEcommerce(999L));
    }
}
