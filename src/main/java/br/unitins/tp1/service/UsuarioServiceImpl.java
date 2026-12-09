package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import br.unitins.tp1.util.SenhaUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {
    private static final Logger LOG = Logger.getLogger(UsuarioServiceImpl.class);

    @Inject
    UsuarioRepository repository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    KeycloakService keycloakService;

    @Override
    public List<Usuario> findAll() {
        return repository.listAll();
    }

    @Override
    public Usuario findById(Long id) {
        Usuario usuario = repository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuario nao encontrado.");
        }
        return usuario;
    }

    @Override
    @Transactional
    public Usuario create(UsuarioDTO dto) {
        LOG.debug("UsuarioServiceImpl.create: processando operacao");
        if (repository.findByEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT)) != null) {
            throw new ConflictException("Ja existe um usuario cadastrado com este email.");
        }
        Perfil perfil = dto.perfil() != null ? dto.perfil() : Perfil.ADMIN;
        String keycloakId = keycloakService.criarUsuario(dto.nome(), dto.email().trim().toLowerCase(java.util.Locale.ROOT), dto.senha(), perfil);

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        usuario.setSenha(SenhaUtil.hash(dto.senha()));
        usuario.setCargo(dto.cargo());
        usuario.setPerfil(perfil);
        usuario.setAtivo(dto.ativo() != null ? dto.ativo() : Boolean.TRUE);
        usuario.setKeycloakId(keycloakId);
        repository.persist(usuario);
        if (perfil == Perfil.CLIENTE) {
            Cliente cliente = new Cliente();
            cliente.setUsuario(usuario);
            clienteRepository.persist(cliente);
        }
        repository.flush();
        if (!usuario.getAtivo()) keycloakService.atualizarUsuario(keycloakId, usuario.getNome(), usuario.getEmail(), false);
        return usuario;
    }

    @Override
    @Transactional
    public void update(Long id, UsuarioUpdateDTO dto) {
        LOG.debug("UsuarioServiceImpl.update: processando operacao");
        Usuario atual = repository.findById(id, jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        if (atual == null) throw new NotFoundException("Usuario nao encontrado.");
        atual.verificarVersion(dto.version());
        Usuario existente = repository.findByEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        if (existente != null && !existente.getId().equals(id)) {
            throw new ConflictException("Ja existe um usuario cadastrado com este email.");
        }
        Perfil anterior = atual.getPerfil();
        atual.setNome(dto.nome());
        atual.setEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        atual.setCargo(dto.cargo());
        if (dto.perfil() != null) {
            atual.setPerfil(dto.perfil());
        }
        if (dto.ativo() != null) {
            atual.setAtivo(dto.ativo());
        }
        if (atual.getPerfil() == Perfil.CLIENTE && clienteRepository.findByUsuarioId(id) == null) {
            Cliente cliente = new Cliente();
            cliente.setUsuario(atual);
            clienteRepository.persist(cliente);
        }
        repository.flush();
        if (anterior != atual.getPerfil()) keycloakService.atualizarPerfil(atual.getKeycloakId(), atual.getPerfil());
        keycloakService.atualizarUsuario(atual.getKeycloakId(), atual.getNome(), atual.getEmail(), atual.getAtivo());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("UsuarioServiceImpl.delete: processando operacao");
        Usuario atual = findById(id);
        String keycloakId = atual.getKeycloakId();
        Cliente cliente = clienteRepository.findByUsuarioId(id);
        if (cliente != null) clienteRepository.delete(cliente);
        repository.delete(atual);
        repository.flush();
        keycloakService.excluirUsuario(keycloakId);
    }
}
