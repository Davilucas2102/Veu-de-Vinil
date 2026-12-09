package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.EstiloMusicalDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.EstiloMusical;
import br.unitins.tp1.repository.EstiloMusicalRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EstiloMusicalServiceImpl implements EstiloMusicalService {
    private static final Logger LOG = Logger.getLogger(EstiloMusicalServiceImpl.class);

    @Inject
    EstiloMusicalRepository repository;

    @Override
    public List<EstiloMusical> findAll() {
        return repository.listAll();
    }

    @Override
    public EstiloMusical findById(Long id) {
        EstiloMusical estilo = repository.findById(id);
        if (estilo == null) {
            throw new NotFoundException("Estilo musical nao encontrado.");
        }
        return estilo;
    }

    @Override
    @Transactional
    public EstiloMusical create(EstiloMusicalDTO dto) {
        LOG.debug("EstiloMusicalServiceImpl.create: processando operacao");
        if (repository.findByNomeExato(dto.nome()) != null) {
            throw new ConflictException("Ja existe um estilo musical com esse nome.");
        }
        EstiloMusical estilo = new EstiloMusical();
        estilo.setNome(dto.nome());
        estilo.setDescricao(dto.descricao());
        repository.persist(estilo);
        return estilo;
    }

    @Override
    @Transactional
    public void update(Long id, EstiloMusicalDTO dto) {
        LOG.debug("EstiloMusicalServiceImpl.update: processando operacao");
        EstiloMusical atual = findById(id);
        atual.verificarVersion(dto.version());
        EstiloMusical existente = repository.findByNomeExato(dto.nome());
        if (existente != null && !existente.getId().equals(id)) {
            throw new ConflictException("Ja existe um estilo musical com esse nome.");
        }
        atual.setNome(dto.nome());
        atual.setDescricao(dto.descricao());
        repository.flush();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("EstiloMusicalServiceImpl.delete: processando operacao");
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Estilo musical nao encontrado.");
        }
    }
}
