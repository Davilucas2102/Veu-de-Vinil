package br.unitins.tp1.service;

import java.util.Locale;
import java.util.Objects;
import org.jboss.logging.Logger;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import br.unitins.tp1.util.CpfUtil;
import br.unitins.tp1.util.SenhaUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ServiceUnavailableException;

@ApplicationScoped
public class CadastroEcommerceServiceImpl implements CadastroEcommerceService {
    private static final Logger LOG = Logger.getLogger(CadastroEcommerceServiceImpl.class);
    @Inject UsuarioRepository usuarioRepository;
    @Inject ClienteRepository clienteRepository;
    @Inject KeycloakService keycloakService;
    @Inject UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject TransactionSynchronizationRegistry transacao;

    @Override
    @Transactional
    public CadastroResponseDTO simples(CadastroSimplesDTO dto) {
        LOG.debug("CadastroEcommerceServiceImpl.simples: processando operacao");
        return criar(dto, null);
    }

    @Override
    @Transactional
    public CadastroResponseDTO completo(CadastroCompletoDTO dto) {
        LOG.debug("CadastroEcommerceServiceImpl.completo: processando operacao");
        return criar(dto.dadosBasicos(), dto.complemento());
    }

    private CadastroResponseDTO criar(CadastroSimplesDTO dto, ComplementoCadastroDTO complemento) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.findByEmail(email) != null) {
            throw new ConflictException("Ja existe um usuario cadastrado com este email.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(SenhaUtil.hash(dto.senha()));
        usuario.setPerfil(Perfil.CLIENTE);
        usuario.setCargo("Cliente");
        usuario.setAtivo(true);
        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setCadastroCompleto(false);
        if (complemento != null) preencher(cliente, complemento);

        // Valida restricoes locais antes de criar a conta externa.
        usuarioRepository.persist(usuario);
        clienteRepository.persistAndFlush(cliente); // Endereco persistido por cascade.
        String id = keycloakService.criarUsuario(usuario.getNome(), email, dto.senha(), Perfil.CLIENTE);
        if (id == null || id.isBlank()) {
            throw new ServiceUnavailableException("Keycloak nao retornou o identificador da conta.");
        }
        try {
            transacao.registerInterposedSynchronization(new Synchronization() {
                @Override public void beforeCompletion() {}
                @Override public void afterCompletion(int status) {
                    if (status == Status.STATUS_ROLLEDBACK) compensar(id);
                }
            });
        } catch (RuntimeException e) {
            compensar(id);
            throw e;
        }
        usuario.setKeycloakId(id);
        usuarioRepository.flush();
        return CadastroResponseDTO.fromEntity(cliente);
    }

    @Override
    @Transactional
    public CadastroResponseDTO complementar(ComplementoCadastroDTO dto) {
        LOG.debug("CadastroEcommerceServiceImpl.complementar: processando operacao");
        Cliente cliente = usuarioAutenticadoService.getClienteLogado();
        clienteRepository.getEntityManager().refresh(cliente, LockModeType.PESSIMISTIC_WRITE);
        if (!cliente.getEnderecos().isEmpty()) {
            throw new ConflictException("O cliente ja possui endereco cadastrado.");
        }
        preencher(cliente, dto);
        clienteRepository.flush();
        return CadastroResponseDTO.fromEntity(cliente);
    }

    private void preencher(Cliente cliente, ComplementoCadastroDTO dto) {
        String cpf = CpfUtil.normalizarOpcional(dto.cpf());
        if (!CpfUtil.valido(cpf)) throw new BadRequestException("CPF invalido.");
        Cliente existente = clienteRepository.findByCpf(cpf);
        if (existente != null && (cliente.getId() == null || !Objects.equals(cliente.getId(), existente.getId()))) {
            throw new ConflictException("Ja existe um cliente cadastrado com este CPF.");
        }
        cliente.setCpf(cpf);
        cliente.setTelefone(dto.telefone());
        cliente.setDataNascimento(dto.dataNascimento());
        EnderecoDTO dados = dto.endereco();
        Endereco endereco = new Endereco();
        endereco.setCep(dados.cep());
        endereco.setLogradouro(dados.logradouro());
        endereco.setNumero(dados.numero());
        endereco.setComplemento(dados.complemento());
        endereco.setBairro(dados.bairro());
        endereco.setCidade(dados.cidade());
        endereco.setEstado(UnidadeFederativa.validar(dados.estado()).name());
        endereco.setPrincipal(true);
        endereco.setCliente(cliente);
        cliente.getEnderecos().add(endereco);
        cliente.setCadastroCompleto(br.unitins.tp1.util.CadastroUtil.completo(cliente));
    }

    private void compensar(String id) {
        try { keycloakService.excluirUsuario(id); }
        catch (RuntimeException e) { LOG.warn("Falha ao compensar criacao de conta no Keycloak; requer conciliacao administrativa."); }
    }
}
