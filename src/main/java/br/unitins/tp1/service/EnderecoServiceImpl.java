package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.repository.EnderecoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {
    private static final Logger LOG = Logger.getLogger(EnderecoServiceImpl.class);
    @Inject UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject EnderecoRepository enderecoRepository;

    @Override
    @Transactional
    public List<EnderecoResponseDTO> listarDoClienteLogado() {
        LOG.debug("EnderecoServiceImpl.listarDoClienteLogado: consulta");
        Long idCliente = usuarioAutenticadoService.getClienteLogado().getId();
        return enderecoRepository.findByClienteId(idCliente).stream()
                .map(EnderecoResponseDTO::fromEntity).toList();
    }
}
