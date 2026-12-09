package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.VinilEcommerceResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejosServiceImpl implements ListaDesejosService {
    private static final Logger LOG = Logger.getLogger(ListaDesejosServiceImpl.class);
    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject
    ClienteRepository clienteRepository;
    @Inject
    VinilRepository vinilRepository;

    @Override
    @Transactional
    public List<VinilEcommerceResponseDTO> listar() {
        return usuarioAutenticadoService.getClienteLogado().getListaDesejos().stream()
                .map(VinilEcommerceResponseDTO::fromEntity).toList();
    }

    @Override
    @Transactional
    public void adicionar(Long idVinil) {
        LOG.debug("ListaDesejosServiceImpl.adicionar: processando operacao");
        Cliente cliente = clienteParaAlteracao();
        validarId(idVinil);
        // Operacao idempotente: nao insere o mesmo vinil duas vezes.
        if (cliente.getListaDesejos().stream().anyMatch(v -> idVinil.equals(v.getId()))) {
            return;
        }
        Vinil vinil = vinilRepository.findDisponivelById(idVinil);
        if (vinil == null) {
            throw new NotFoundException("Vinil nao encontrado ou indisponivel.");
        }
        cliente.getListaDesejos().add(vinil);
    }

    @Override
    @Transactional
    public void remover(Long idVinil) {
        LOG.debug("ListaDesejosServiceImpl.remover: processando operacao");
        Cliente cliente = clienteParaAlteracao();
        validarId(idVinil);
        // Remover novamente nao causa erro nem altera listas de outros clientes.
        cliente.getListaDesejos().removeIf(v -> idVinil.equals(v.getId()));
    }

    private Cliente clienteParaAlteracao() {
        Cliente cliente = usuarioAutenticadoService.getClienteLogado();
        // Serializa alteracoes concorrentes da lista do mesmo cliente.
        Cliente bloqueado = clienteRepository.findById(cliente.getId(), LockModeType.PESSIMISTIC_WRITE);
        if (bloqueado == null) {
            throw new NotFoundException("Cliente nao encontrado.");
        }
        return bloqueado;
    }

    private void validarId(Long idVinil) {
        if (idVinil == null || idVinil <= 0) {
            throw new BadRequestException("ID do vinil invalido.");
        }
    }
}
