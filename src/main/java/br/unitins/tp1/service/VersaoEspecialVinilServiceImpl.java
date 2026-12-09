package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.VersaoEspecialVinilDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.VersaoEspecialVinil;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.VersaoEspecialVinilRepository;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.BadRequestException;

@ApplicationScoped
public class VersaoEspecialVinilServiceImpl implements VersaoEspecialVinilService {
    private static final Logger LOG = Logger.getLogger(VersaoEspecialVinilServiceImpl.class);

    @Inject
    VersaoEspecialVinilRepository repository;

    @Inject
    VinilRepository vinilRepository;

    @Inject
    VinilMapper mapper;

    @Override
    @Transactional
    public VersaoEspecialVinil create(VersaoEspecialVinilDTO dto) {
        LOG.debug("VersaoEspecialVinilServiceImpl.create: processando operacao");
        if (vinilRepository.findByCodigoBarras(dto.codigoBarras()) != null) {
            throw new ConflictException("Ja existe um vinil cadastrado com este codigo de barras.");
        }
        VersaoEspecialVinil v = new VersaoEspecialVinil();
        v.setVinilBase(validarVinilBase(dto.idVinilBase()));
        mapper.preencher(v, dto);
        v.setTipoEdicao(dto.tipoEdicao());
        v.setItemExtra(dto.itemExtra());
        repository.persist(v);
        inicializar(v);
        return v;
    }

    @Override
    @Transactional
    public void update(Long id, VersaoEspecialVinilDTO dto) {
        LOG.debug("VersaoEspecialVinilServiceImpl.update: processando operacao");
        Vinil bloqueado = vinilRepository.findByIdParaCompra(id);
        if (!(bloqueado instanceof VersaoEspecialVinil v)) {
            throw new NotFoundException("Versao especial de vinil nao encontrada.");
        }
        v.verificarVersion(dto.version());
        Vinil existente = vinilRepository.findByCodigoBarras(dto.codigoBarras());
        if (existente != null && !existente.getId().equals(id)) {
            throw new ConflictException("Ja existe um vinil cadastrado com este codigo de barras.");
        }
        v.setVinilBase(validarVinilBase(dto.idVinilBase()));
        mapper.preencher(v, dto);
        v.setTipoEdicao(dto.tipoEdicao());
        v.setItemExtra(dto.itemExtra());
        repository.flush();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("VersaoEspecialVinilServiceImpl.delete: processando operacao");
        if (!(vinilRepository.findByIdParaCompra(id) instanceof VersaoEspecialVinil)) {
            throw new NotFoundException("Versao especial de vinil nao encontrada.");
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public VersaoEspecialVinil findById(Long id) {
        VersaoEspecialVinil v = repository.findById(id);
        if (v == null) {
            throw new NotFoundException("Versao especial de vinil nao encontrada.");
        }
        inicializar(v);
        return v;
    }

    @Override
    @Transactional
    public List<VersaoEspecialVinil> findAll() {
        List<VersaoEspecialVinil> lista = repository.listAll();
        lista.forEach(this::inicializar);
        return lista;
    }

    private Vinil validarVinilBase(Long id) {
        if (id == null || id <= 0) throw new BadRequestException("Selecione o vinil original.");
        Vinil base = vinilRepository.findByIdParaCompra(id);
        if (base == null) throw new NotFoundException("Vinil original nao encontrado.");
        if (base instanceof VersaoEspecialVinil) {
            throw new BadRequestException("O vinil base deve ser original, nao uma versao especial.");
        }
        return base;
    }

    private void inicializar(VersaoEspecialVinil v) {
        v.getCantores().size();
        v.getMusicas().size();
    }
}
