package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.Objects;
import br.unitins.tp1.dto.ClienteEcommerceResponseDTO;
import br.unitins.tp1.dto.MeuPerfilUpdateDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class MeuPerfilServiceImpl implements MeuPerfilService {
    private static final Logger LOG = Logger.getLogger(MeuPerfilServiceImpl.class);
    @Inject UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject ClienteRepository clienteRepository;
    @Inject UsuarioRepository usuarioRepository;
    @Inject KeycloakService keycloakService;

    @Override
    @Transactional
    public ClienteEcommerceResponseDTO consultar() {
        return ClienteEcommerceResponseDTO.fromEntity(usuarioAutenticadoService.getClienteLogado());
    }

    @Override
    @Transactional
    public ClienteEcommerceResponseDTO atualizar(MeuPerfilUpdateDTO dto) {
        LOG.debug("MeuPerfilServiceImpl.atualizar: processando operacao");
        Cliente cliente = usuarioAutenticadoService.getClienteLogado();
        cliente.verificarVersion(dto.version());
        Usuario usuario = cliente.getUsuario();
        Usuario existenteEmail = usuarioRepository.findByEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        if (existenteEmail != null && !Objects.equals(existenteEmail.getId(), usuario.getId())) {
            throw new ConflictException("Ja existe um usuario cadastrado com este email.");
        }
        String cpf = br.unitins.tp1.util.CpfUtil.normalizarOpcional(dto.cpf());
        if (cpf != null) {
            Cliente existenteCpf = clienteRepository.findByCpf(cpf);
            if (existenteCpf != null && !Objects.equals(existenteCpf.getId(), cliente.getId())) {
                throw new ConflictException("Ja existe um cliente cadastrado com este CPF.");
            }
        }
        boolean sincronizar = !Objects.equals(usuario.getNome(), dto.nome())
                || !Objects.equals(usuario.getEmail(), dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().trim().toLowerCase(java.util.Locale.ROOT));
        cliente.setCpf(cpf);
        cliente.setTelefone(dto.telefone());
        cliente.setDataNascimento(dto.dataNascimento());
        cliente.setCadastroCompleto(br.unitins.tp1.util.CadastroUtil.completo(cliente));

        // Detecta restricoes locais antes de solicitar a alteracao externa.
        clienteRepository.flush();
        if (sincronizar) {
            keycloakService.atualizarUsuario(usuario.getKeycloakId(), usuario.getNome(),
                    usuario.getEmail(), usuario.getAtivo());
        }
        return ClienteEcommerceResponseDTO.fromEntity(cliente);
    }
}
