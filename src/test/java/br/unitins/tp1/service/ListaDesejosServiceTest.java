package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.persistence.LockModeType;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ForbiddenException;

@ExtendWith(MockitoExtension.class)
class ListaDesejosServiceTest {
    @Mock UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock ClienteRepository clienteRepository;
    @Mock VinilRepository vinilRepository;
    @InjectMocks ListaDesejosServiceImpl service;
    Cliente cliente;
    Vinil vinil;

    @BeforeEach
    void preparar() {
        cliente = new Cliente();
        cliente.setId(1L);
        vinil = new Vinil();
        vinil.setId(10L);
    }

    void autenticarParaAlteracao() {
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(cliente);
        when(clienteRepository.findById(1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(cliente);
    }

    @Test void listarVazia() {
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(cliente);
        assertTrue(service.listar().isEmpty());
    }

    @Test void adicionarSemDuplicar() {
        autenticarParaAlteracao();
        when(vinilRepository.findDisponivelById(10L)).thenReturn(vinil);
        service.adicionar(10L);
        service.adicionar(10L);
        assertEquals(1, cliente.getListaDesejos().size());
        verify(vinilRepository, times(1)).findDisponivelById(10L);
    }

    @Test void adicionarInexistente() {
        autenticarParaAlteracao();
        assertThrows(NotFoundException.class, () -> service.adicionar(99L));
        assertTrue(cliente.getListaDesejos().isEmpty());
    }

    @Test void removerSomenteDaListaDoClienteLogado() {
        autenticarParaAlteracao();
        Cliente outro = new Cliente();
        outro.setId(2L);
        cliente.getListaDesejos().add(vinil);
        outro.getListaDesejos().add(vinil);
        service.remover(10L);
        service.remover(10L);
        assertTrue(cliente.getListaDesejos().isEmpty());
        assertEquals(1, outro.getListaDesejos().size());
        verify(clienteRepository, never()).findById(eq(2L), any(LockModeType.class));
    }

    @Test void clienteNaoAutorizadoNaoConsultaRepositorioDeVinis() {
        when(usuarioAutenticadoService.getClienteLogado()).thenThrow(new ForbiddenException());
        assertThrows(ForbiddenException.class, () -> service.adicionar(10L));
        verifyNoInteractions(clienteRepository, vinilRepository);
    }
}
