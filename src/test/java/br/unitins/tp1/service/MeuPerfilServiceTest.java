package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import br.unitins.tp1.dto.MeuPerfilUpdateDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.ServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MeuPerfilServiceTest {
    @Mock UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock ClienteRepository clienteRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock KeycloakService keycloakService;
    @InjectMocks MeuPerfilServiceImpl service;

    private Cliente cliente(long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id + 100);
        usuario.setNome("Cliente " + id);
        usuario.setEmail("cliente" + id + "@example.com");
        usuario.setKeycloakId("subject-" + id);
        usuario.setPerfil(Perfil.CLIENTE);
        usuario.setCargo("Cliente");
        usuario.setSenha("hash-original");
        usuario.setAtivo(true);
        Cliente c = new Cliente();
        c.setId(id);
        c.setUsuario(usuario);
        return c;
    }

    private MeuPerfilUpdateDTO novosDados() {
        return new MeuPerfilUpdateDTO("Novo Nome", "novo@example.com", "529.982.247-25",
                "63999999999", LocalDate.of(2000, 1, 1));
    }

    @Test void consultaRetornaApenasClienteAtual() {
        Cliente a = cliente(1), b = cliente(2);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a, b);
        assertEquals(1L, service.consultar().id());
        assertEquals(2L, service.consultar().id());
        verifyNoInteractions(clienteRepository, usuarioRepository, keycloakService);
    }

    @Test void atualizaApenasClienteAtualESincronizaKeycloak() {
        Cliente a = cliente(1), b = cliente(2);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a, b);
        var resultado = service.atualizar(novosDados());
        assertEquals(1L, resultado.id());
        assertEquals("Novo Nome", resultado.nome());
        assertEquals("novo@example.com", resultado.email());
        assertEquals("52998224725", resultado.cpf());
        assertEquals("63999999999", resultado.telefone());
        assertEquals(LocalDate.of(2000, 1, 1), resultado.dataNascimento());
        assertFalse(resultado.cadastroCompleto()); // ainda nao possui endereco
        assertEquals(Perfil.CLIENTE, a.getUsuario().getPerfil());
        assertEquals("Cliente", a.getUsuario().getCargo());
        assertEquals("hash-original", a.getUsuario().getSenha());
        assertEquals("subject-1", a.getUsuario().getKeycloakId());
        assertTrue(a.getUsuario().getAtivo());
        var ordem = inOrder(clienteRepository, keycloakService);
        ordem.verify(clienteRepository).flush();
        ordem.verify(keycloakService).atualizarUsuario("subject-1", "Novo Nome", "novo@example.com", true);
        assertEquals("cliente2@example.com", service.consultar().email());
    }

    @Test void rejeitaEmailDeOutraConta() {
        Cliente a = cliente(1), b = cliente(2);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a);
        when(usuarioRepository.findByEmail("novo@example.com")).thenReturn(b.getUsuario());
        assertThrows(ConflictException.class, () -> service.atualizar(novosDados()));
        assertEquals("cliente1@example.com", a.getUsuario().getEmail());
        verifyNoInteractions(clienteRepository, keycloakService);
    }

    @Test void rejeitaCpfDeOutraConta() {
        Cliente a = cliente(1), b = cliente(2);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a);
        when(clienteRepository.findByCpf("52998224725")).thenReturn(b);
        assertThrows(ConflictException.class, () -> service.atualizar(novosDados()));
        assertNull(a.getCpf());
        assertEquals("cliente1@example.com", a.getUsuario().getEmail());
        verify(clienteRepository, never()).flush();
        verifyNoInteractions(keycloakService);
    }

    @Test void permiteManterEmailECpfDaPropriaContaSemChamadaRemota() {
        Cliente a = cliente(1);
        a.setCpf("52998224725");
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a);
        when(usuarioRepository.findByEmail(a.getUsuario().getEmail())).thenReturn(a.getUsuario());
        when(clienteRepository.findByCpf(a.getCpf())).thenReturn(a);
        var dto = new MeuPerfilUpdateDTO(a.getUsuario().getNome(), a.getUsuario().getEmail(), a.getCpf(), "63999999999", null);
        assertEquals("63999999999", service.atualizar(dto).telefone());
        verifyNoInteractions(keycloakService);
    }

    @Test void propagaFalhaDoKeycloakParaRollbackDaTransacao() {
        Cliente a = cliente(1);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a);
        doThrow(new ServiceUnavailableException()).when(keycloakService)
                .atualizarUsuario("subject-1", "Novo Nome", "novo@example.com", true);
        assertThrows(ServiceUnavailableException.class, () -> service.atualizar(novosDados()));
        // O rollback real precisa ser verificado em teste de integracao.
    }

    @Test void clienteSemVinculoNaoPodeEditar() {
        when(usuarioAutenticadoService.getClienteLogado()).thenThrow(new ForbiddenException());
        assertThrows(ForbiddenException.class, () -> service.atualizar(novosDados()));
        verifyNoInteractions(clienteRepository, usuarioRepository, keycloakService);
    }
    @Test void rejeitaCpfComDigitosVerificadoresInvalidos() {
        Cliente a = cliente(1);
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(a);
        var dto = new MeuPerfilUpdateDTO("Novo Nome", "novo@example.com", "12345678901",
                "63999999999", LocalDate.of(2000, 1, 1));
        assertThrows(jakarta.ws.rs.BadRequestException.class, () -> service.atualizar(dto));
        verifyNoInteractions(keycloakService);
        verify(clienteRepository, never()).flush();
    }
}
