package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.MusicaDTO;
import br.unitins.tp1.model.Musica;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.MusicaRepository;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class MusicaServiceImpl implements MusicaService {
    private static final Logger LOG = Logger.getLogger(MusicaServiceImpl.class);

    @Inject
    MusicaRepository repository;

    @Inject
    VinilRepository vinilRepository;

    @Override
    public List<Musica> findAll() {
        return repository.listAll();
    }

    @Override
    public Musica findById(Long id) {
        Musica musica = repository.findById(id);
        if (musica == null) {
            throw new NotFoundException("Musica nao encontrada.");
        }
        return musica;
    }

    @Override
    public List<Musica> findByVinil(Long idVinil) {
        return repository.findByVinil(idVinil);
    }

    @Override
    public List<Musica> findByTitulo(String titulo) {
        return repository.findByTitulo(titulo);
    }

    @Override
    @Transactional
    public Musica create(MusicaDTO dto) {
        LOG.debug("MusicaServiceImpl.create: processando operacao");
        Vinil vinil = buscarVinil(dto.idVinil());
        Musica musica = new Musica();
        musica.setTitulo(dto.titulo());
        musica.setFaixa(dto.faixa());
        musica.setDuracao(dto.duracao());
        musica.setVinil(vinil);
        repository.persist(musica);
        return musica;
    }

    @Override
    @Transactional
    public void update(Long id, MusicaDTO dto) {
        LOG.debug("MusicaServiceImpl.update: processando operacao");
        Musica atual = findById(id);
        atual.verificarVersion(dto.version());
        Vinil vinil = buscarVinil(dto.idVinil());
        atual.setTitulo(dto.titulo());
        atual.setFaixa(dto.faixa());
        atual.setDuracao(dto.duracao());
        atual.setVinil(vinil);
        repository.flush();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("MusicaServiceImpl.delete: processando operacao");
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Musica nao encontrada.");
        }
    }

    private Vinil buscarVinil(Long idVinil) {
        Vinil vinil = vinilRepository.findById(idVinil);
        if (vinil == null) {
            throw new BadRequestException("Vinil nao encontrado.");
        }
        return vinil;
    }
}
