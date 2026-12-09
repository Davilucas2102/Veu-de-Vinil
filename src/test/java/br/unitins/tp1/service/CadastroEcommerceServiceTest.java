package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import br.unitins.tp1.util.SenhaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CadastroEcommerceServiceTest {
    @Mock UsuarioRepository usuarioRepository;
    @Mock ClienteRepository clienteRepository;
    @Mock KeycloakService keycloakService;
    @Mock UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock TransactionSynchronizationRegistry transacao;
    @Mock EntityManager entityManager;
    @InjectMocks CadastroEcommerceServiceImpl service;

    private CadastroSimplesDTO simples() { return new CadastroSimplesDTO("Cliente Teste", "NOVO@example.com", "senha123"); }
    private EnderecoDTO endereco() { return new EnderecoDTO("77000-000", "Rua Teste", "10", null, "Centro", "Palmas", "to", false); }
    private CadastroCompletoDTO completo(String cpf) {
        return new CadastroCompletoDTO("Cliente Teste", "NOVO@example.com", "senha123", cpf,
                "63999999999", LocalDate.of(2000, 1, 1), endereco());
    }
    private void contaCriada() { when(keycloakService.criarUsuario("Cliente Teste", "novo@example.com", "senha123", Perfil.CLIENTE)).thenReturn("subject-novo"); }

    @Test void cadastraSimplesComPerfilFixoEHash() {
        contaCriada();
        var resposta = service.simples(simples());
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).persist(captor.capture());
        Usuario u = captor.getValue();
        assertEquals(Perfil.CLIENTE, u.getPerfil());
        assertEquals("subject-novo", u.getKeycloakId());
        assertTrue(SenhaUtil.verificar("senha123", u.getSenha()));
        assertNotEquals("senha123", u.getSenha());
        assertEquals("novo@example.com", resposta.cliente().email());
        assertFalse(resposta.cliente().cadastroCompleto());
        assertTrue(resposta.enderecos().isEmpty());
    }

    @Test void cadastraCompletoComEnderecoPrincipal() {
        contaCriada();
        var resposta = service.completo(completo("529.982.247-25"));
        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).persistAndFlush(captor.capture());
        Cliente c = captor.getValue();
        assertSame(c, c.getEnderecos().get(0).getCliente());
        assertEquals("52998224725", resposta.cliente().cpf());
        assertTrue(resposta.cliente().cadastroCompleto());
        assertTrue(resposta.enderecos().get(0).principal());
        assertEquals("TO", resposta.enderecos().get(0).estado());
    }

    @Test void rejeitaEmailDuplicadoAntesDeCriarConta() {
        when(usuarioRepository.findByEmail("novo@example.com")).thenReturn(new Usuario());
        assertThrows(ConflictException.class, () -> service.simples(simples()));
        verifyNoInteractions(keycloakService, clienteRepository);
    }

    @Test void rejeitaCpfInvalidoAntesDeCriarConta() {
        assertThrows(BadRequestException.class, () -> service.completo(completo("11111111111")));
        verifyNoInteractions(keycloakService);
        verify(usuarioRepository, never()).persist(any(Usuario.class));
    }

    @Test void rejeitaCpfDuplicado() {
        when(clienteRepository.findByCpf("52998224725")).thenReturn(new Cliente());
        assertThrows(ConflictException.class, () -> service.completo(completo("52998224725")));
        verifyNoInteractions(keycloakService);
        verify(clienteRepository, never()).persistAndFlush(any(Cliente.class));
    }

    @Test void falhaSeKeycloakNaoRetornaId() {
        assertThrows(ServiceUnavailableException.class, () -> service.simples(simples()));
        verifyNoInteractions(transacao);
    }

    @Test void compensaContaExternaSeBancoReverter() {
        contaCriada();
        service.simples(simples());
        ArgumentCaptor<Synchronization> captor = ArgumentCaptor.forClass(Synchronization.class);
        verify(transacao).registerInterposedSynchronization(captor.capture());
        captor.getValue().afterCompletion(Status.STATUS_ROLLEDBACK);
        verify(keycloakService).excluirUsuario("subject-novo");
    }

    @Test void naoExcluiContaQuandoBancoConfirma() {
        contaCriada();
        service.simples(simples());
        ArgumentCaptor<Synchronization> captor = ArgumentCaptor.forClass(Synchronization.class);
        verify(transacao).registerInterposedSynchronization(captor.capture());
        captor.getValue().afterCompletion(Status.STATUS_COMMITTED);
        verify(keycloakService, never()).excluirUsuario(anyString());
    }

    @Test void complementaSomenteClienteAutenticadoSemCriarOutraConta() {
        Cliente c = new Cliente(); c.setId(1L); c.setUsuario(new Usuario());
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(c);
        when(clienteRepository.getEntityManager()).thenReturn(entityManager);
        var resposta = service.complementar(completo("52998224725").complemento());
        verify(entityManager).refresh(c, LockModeType.PESSIMISTIC_WRITE);
        assertEquals(1L, resposta.cliente().id());
        assertTrue(resposta.cliente().cadastroCompleto());
        assertSame(c, c.getEnderecos().get(0).getCliente());
        verifyNoInteractions(keycloakService, usuarioRepository);
    }

    @Test void impedeComplementoDuplicado() {
        Cliente c = new Cliente(); c.getEnderecos().add(new Endereco());
        when(usuarioAutenticadoService.getClienteLogado()).thenReturn(c);
        when(clienteRepository.getEntityManager()).thenReturn(entityManager);
        assertThrows(ConflictException.class, () -> service.complementar(completo("52998224725").complemento()));
        verifyNoInteractions(keycloakService, usuarioRepository);
    }

    @Test void rejeitaUfInexistenteNoBackend() {
        var dto = completo("52998224725");
        var e = new EnderecoDTO("77000-000", "Rua", "10", null, "Centro", "Palmas", "XX", true);
        var invalido = new CadastroCompletoDTO(dto.nome(), dto.email(), dto.senha(), dto.cpf(), dto.telefone(), dto.dataNascimento(), e);
        assertThrows(BadRequestException.class, () -> service.completo(invalido));
        verifyNoInteractions(keycloakService);
        verify(usuarioRepository, never()).persist(any(Usuario.class));
    }
}
