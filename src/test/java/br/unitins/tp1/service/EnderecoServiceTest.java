package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.repository.EnderecoRepository;
import jakarta.ws.rs.ForbiddenException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTest {
    @Mock UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock EnderecoRepository enderecoRepository;
    @InjectMocks EnderecoServiceImpl service;

    @Test void consultaSomenteClienteLogado() {
        Cliente a = new Cliente(); a.setId(1L);
        Cliente b = new Cliente(); b.setId(2L);
        Endereco ea = new Endereco(); ea.setId(11L); ea.setCidade("Palmas"); ea.setCliente(a);
        Endereco eb = new Endereco(); eb.setId(22L); eb.setCliente(b);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a, b);
        when(enderecoRepository.findByClienteId(1L)).thenReturn(List.of(ea));
        when(enderecoRepository.findByClienteId(2L)).thenReturn(List.of(eb));
        var primeira = service.listarDoClienteLogado();
        assertEquals(1, primeira.size());
        assertEquals(11L, primeira.get(0).id());
        assertEquals("Palmas", primeira.get(0).cidade());
        verify(enderecoRepository).findByClienteId(1L);
        verifyNoMoreInteractions(enderecoRepository);
        var segunda = service.listarDoClienteLogado();
        assertEquals(1, segunda.size());
        assertEquals(22L, segunda.get(0).id());
        verify(enderecoRepository).findByClienteId(2L);
        verifyNoMoreInteractions(enderecoRepository);
    }

    @Test void clienteSemEnderecos() {
        Cliente cliente = new Cliente(); cliente.setId(3L);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(cliente);
        when(enderecoRepository.findByClienteId(3L)).thenReturn(List.of());
        assertTrue(service.listarDoClienteLogado().isEmpty());
    }

    @Test void clienteSemVinculoNaoConsultaBancoDeEnderecos() {
        when(usuarioAutenticadoService.getClienteLogado()).thenThrow(new ForbiddenException());
        assertThrows(ForbiddenException.class, service::listarDoClienteLogado);
        verifyNoInteractions(enderecoRepository);
    }
}
