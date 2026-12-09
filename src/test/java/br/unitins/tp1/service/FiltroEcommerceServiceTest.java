package br.unitins.tp1.service;

import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.TipoFiltroVinil;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.ws.rs.BadRequestException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FiltroEcommerceServiceTest {
    @Mock VinilRepository repository;
    @InjectMocks VinilServiceImpl service;

    @Test void filtraCorNormalizada() {
        Vinil v = new Vinil();
        when(repository.findDisponiveisByCor(CorDisco.VERDE)).thenReturn(List.of(v));
        assertEquals(List.of(v), service.filtrarDisponiveis(TipoFiltroVinil.COR, " verde "));
    }
    @Test void filtraCantorOuBanda() {
        when(repository.findDisponiveisByArtista("Charli XCX")).thenReturn(List.of());
        assertTrue(service.filtrarDisponiveis(TipoFiltroVinil.CANTOR_BANDA, " Charli XCX ").isEmpty());
        verify(repository).findDisponiveisByArtista("Charli XCX");
    }
    @Test void filtraGenero() {
        Vinil v = new Vinil();
        when(repository.findDisponiveisByGenero("Pop")).thenReturn(List.of(v));
        assertEquals(List.of(v), service.filtrarDisponiveis(TipoFiltroVinil.GENERO, "Pop"));
    }
    @Test void rejeitaCorInvalida() {
        assertThrows(BadRequestException.class, () -> service.filtrarDisponiveis(TipoFiltroVinil.COR, "INVALIDA"));
        verifyNoInteractions(repository);
    }
    @Test void rejeitaFiltroOuValorAusente() {
        assertThrows(BadRequestException.class, () -> service.filtrarDisponiveis(null, "Pop"));
        assertThrows(BadRequestException.class, () -> service.filtrarDisponiveis(TipoFiltroVinil.GENERO, "  "));
        assertThrows(BadRequestException.class, () -> service.filtrarDisponiveis(TipoFiltroVinil.GENERO, "x".repeat(101)));
        verifyNoInteractions(repository);
    }
    @Test void listaCoresDoEnum() {
        assertTrue(service.listarOpcoesFiltro(TipoFiltroVinil.COR).contains("VERDE"));
        assertEquals(CorDisco.values().length, service.listarOpcoesFiltro(TipoFiltroVinil.COR).size());
    }
    @Test void listaArtistasDinamicamente() {
        when(repository.findArtistasDisponiveis()).thenReturn(List.of("Charli XCX", "The Cure"));
        assertEquals(List.of("Charli XCX", "The Cure"), service.listarOpcoesFiltro(TipoFiltroVinil.CANTOR_BANDA));
    }
    @Test void listaGenerosDinamicamente() {
        when(repository.findGenerosDisponiveis()).thenReturn(List.of("Pop", "Rock"));
        assertEquals(List.of("Pop", "Rock"), service.listarOpcoesFiltro(TipoFiltroVinil.GENERO));
    }
}
