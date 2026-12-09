package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.unitins.tp1.dto.VersaoEspecialVinilDTO;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VersaoEspecialVinculoTest {
    @Mock VinilRepository vinilRepository;
    @Mock VersaoEspecialVinilRepository repository;
    @Mock VinilMapper mapper;
    @InjectMocks VersaoEspecialVinilServiceImpl service;

    private VersaoEspecialVinilDTO dto(Long id) {
        return new VersaoEspecialVinilDTO("Especial", 2024, java.math.BigDecimal.TEN, null, "1234567890123",
                StatusVinil.DISPONIVEL, 1, 1L, 1L, java.util.List.of(), null, "Especial", null, id);
    }

    @Test void vinculaAoOriginal() {
        Vinil base = new Vinil(); base.setId(1L);
        when(vinilRepository.findByIdParaCompra(1L)).thenReturn(base);
        var especial = service.create(dto(1L));
        assertSame(base, especial.getVinilBase());
        assertEquals(1L, especial.getIdVinilBase());
        verify(repository).persist(especial);
    }

    @Test void rejeitaBaseEspecial() {
        when(vinilRepository.findByIdParaCompra(2L)).thenReturn(new VersaoEspecialVinil());
        assertThrows(BadRequestException.class, () -> service.create(dto(2L)));
        verifyNoInteractions(repository, mapper);
    }

    @Test void rejeitaBaseInexistente() {
        when(vinilRepository.findByIdParaCompra(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> service.create(dto(999L)));
        verifyNoInteractions(repository, mapper);
    }
}
