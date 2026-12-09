package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteUpdateDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.util.SenhaUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ClienteServiceImpl implements ClienteService {
    private static final Logger LOG = Logger.getLogger(ClienteServiceImpl.class);

    @Inject
    ClienteRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    KeycloakService keycloakService;

    @Override
    public List<Cliente> findAll() {
        return repository.listAll();
    }

    @Override
    public Cliente findById(Long id) {
        Cliente cliente = repository.findById(id);
        if (cliente == null) {
            throw new NotFoundException("Cliente nao encontrado.");
        }
        return cliente;
    }

    @Override
    @Transactional
    public Cliente create(ClienteDTO dto) {
        LOG.debug("ClienteServiceImpl.create: processando operacao");
        if (usuarioRepository.findByEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT)) != null) {
            throw new ConflictException("Ja existe um usuario cadastrado com este email.");
        }
        String cpfNormalizado = normalizarCpf(dto.cpf());
        if (cpfNormalizado != null && repository.findByCpf(cpfNormalizado) != null) {
            throw new ConflictException("Ja existe um cliente cadastrado com este CPF.");
        }

        String keycloakId = keycloakService.criarUsuario(dto.nome(), dto.email().trim().toLowerCase(java.util.Locale.ROOT), dto.senha(), Perfil.CLIENTE);

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        usuario.setSenha(SenhaUtil.hash(dto.senha()));
        usuario.setPerfil(Perfil.CLIENTE);
        usuario.setCargo("Cliente");
        usuario.setAtivo(Boolean.TRUE);
        usuario.setKeycloakId(keycloakId);
        usuarioRepository.persist(usuario);

        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setCpf(cpfNormalizado);
        cliente.setTelefone(dto.telefone());
        cliente.setDataNascimento(dto.dataNascimento());
        cliente.setCadastroCompleto(br.unitins.tp1.util.CadastroUtil.completo(cliente));
        repository.persist(cliente);
        return cliente;
    }

    @Override
    @Transactional
    public void update(Long id, ClienteUpdateDTO dto) {
        LOG.debug("ClienteServiceImpl.update: processando operacao");
        Cliente atual = findById(id);
        atual.verificarVersion(dto.version());
        Usuario usuario = atual.getUsuario();

        Usuario existenteEmail = usuarioRepository.findByEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        if (existenteEmail != null && !existenteEmail.getId().equals(usuario.getId())) {
            throw new ConflictException("Ja existe um usuario cadastrado com este email.");
        }

        String cpfNormalizado = normalizarCpf(dto.cpf());
        if (cpfNormalizado != null) {
            Cliente existenteCpf = repository.findByCpf(cpfNormalizado);
            if (existenteCpf != null && !existenteCpf.getId().equals(id)) {
                throw new ConflictException("Ja existe um cliente cadastrado com este CPF.");
            }
        }

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        atual.setCpf(cpfNormalizado);
        atual.setTelefone(dto.telefone());
        atual.setDataNascimento(dto.dataNascimento());
        atual.setCadastroCompleto(br.unitins.tp1.util.CadastroUtil.completo(atual));
        repository.flush();
        keycloakService.atualizarUsuario(usuario.getKeycloakId(), usuario.getNome(), usuario.getEmail(), usuario.getAtivo());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("ClienteServiceImpl.delete: processando operacao");
        Cliente cliente = findById(id);
        Usuario usuario = cliente.getUsuario();
        String keycloakId = usuario != null ? usuario.getKeycloakId() : null;
        repository.delete(cliente);
        if (usuario != null) {
            usuarioRepository.delete(usuario);
        }
        repository.flush();
        keycloakService.excluirUsuario(keycloakId);
    }

    private String normalizarCpf(String cpf) {
        return br.unitins.tp1.util.CpfUtil.normalizarOpcional(cpf);
    }
}
