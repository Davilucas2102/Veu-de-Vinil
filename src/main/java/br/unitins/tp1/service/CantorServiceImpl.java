package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.CantorDTO;
import br.unitins.tp1.model.Cantor;
import br.unitins.tp1.repository.CantorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class CantorServiceImpl implements CantorService {
    private static final Logger LOG = Logger.getLogger(CantorServiceImpl.class);

    @Inject
    CantorRepository repository;

    @Override
    public List<Cantor> findAll() {
        return repository.listAll();
    }

    @Override
    public Cantor findById(Long id) {
        Cantor cantor = repository.findById(id);
        if (cantor == null) {
            throw new NotFoundException("Cantor nao encontrado.");
        }
        return cantor;
    }

    @Override
    @Transactional
    public Cantor create(CantorDTO dto) {
        LOG.debug("CantorServiceImpl.create: processando operacao");
        Cantor cantor = new Cantor();
        cantor.setNome(dto.nome());
        cantor.setTipo(dto.tipo());
        cantor.setPais(dto.pais());
        repository.persist(cantor);
        return cantor;
    }

    @Override
    @Transactional
    public void update(Long id, CantorDTO dto) {
        LOG.debug("CantorServiceImpl.update: processando operacao");
        Cantor atual = findById(id);
        atual.verificarVersion(dto.version());
        atual.setNome(dto.nome());
        atual.setTipo(dto.tipo());
        atual.setPais(dto.pais());
        repository.flush();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("CantorServiceImpl.delete: processando operacao");
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Cantor nao encontrado.");
        }
    }
}
