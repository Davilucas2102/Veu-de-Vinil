package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.util.List;
import java.util.Arrays;
import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.TipoFiltroVinil;
import jakarta.ws.rs.BadRequestException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import br.unitins.tp1.dto.VinilOpcaoResponseDTO;
import br.unitins.tp1.dto.VinilGrupoResponseDTO;
import br.unitins.tp1.model.VersaoEspecialVinil;
import br.unitins.tp1.repository.VersaoEspecialVinilRepository;
import br.unitins.tp1.dto.VinilDTO;
import br.unitins.tp1.dto.VinilDetalheEcommerceResponseDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.VinilRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class VinilServiceImpl implements VinilService {
    private static final Logger LOG = Logger.getLogger(VinilServiceImpl.class);

    @Inject
    VinilRepository repository;

    @Inject
    VinilMapper mapper;

    @Inject
    VersaoEspecialVinilRepository versoesRepository;

    @Override
    @Transactional
    public Vinil create(VinilDTO dto) {
        LOG.debug("VinilServiceImpl.create: processando operacao");
        if (repository.findByCodigoBarras(dto.codigoBarras()) != null) {
            throw new ConflictException("Ja existe um vinil cadastrado com este codigo de barras.");
        }
        Vinil v = new Vinil();
        mapper.preencher(v, dto);
        repository.persist(v);
        inicializar(v);
        return v;
    }

    @Override
    @Transactional
    public void update(Long id, VinilDTO dto) {
        LOG.debug("VinilServiceImpl.update: processando operacao");
        Vinil atual = repository.findByIdParaCompra(id);
        if (atual == null) {
            throw new NotFoundException("Vinil nao encontrado.");
        }
        atual.verificarVersion(dto.version());
        Vinil existente = repository.findByCodigoBarras(dto.codigoBarras());
        if (existente != null && !existente.getId().equals(id)) {
            throw new ConflictException("Ja existe um vinil cadastrado com este codigo de barras.");
        }
        mapper.preencher(atual, dto);
        repository.flush();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LOG.debug("VinilServiceImpl.delete: processando operacao");
        if (repository.findByIdParaCompra(id) == null) {
            throw new NotFoundException("Vinil nao encontrado.");
        }
        if (repository.possuiVersoes(id)) {
            throw new ConflictException("O vinil original possui versoes especiais vinculadas.");
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public Vinil findById(Long id) {
        Vinil v = repository.findById(id);
        if (v == null) {
            throw new NotFoundException("Vinil nao encontrado.");
        }
        inicializar(v);
        return v;
    }

    @Override
    @Transactional
    public List<Vinil> findAll() {
        List<Vinil> lista = repository.listAll();
        lista.forEach(this::inicializar);
        return lista;
    }

    @Override
    @Transactional
    public List<Vinil> findByTitulo(String titulo) {
        List<Vinil> lista = repository.findByTitulo(titulo);
        lista.forEach(this::inicializar);
        return lista;
    }

    @Override
    @Transactional
    public List<Vinil> findByCantor(Long id) {
        List<Vinil> lista = repository.findByCantor(id);
        lista.forEach(this::inicializar);
        return lista;
    }

    @Override
    @Transactional
    public List<Vinil> findByEstiloMusical(Long id) {
        List<Vinil> lista = repository.findByEstiloMusical(id);
        lista.forEach(this::inicializar);
        return lista;
    }

    @Override
    @Transactional
    public List<Vinil> findDisponiveis(String titulo) {
        List<Vinil> lista = (titulo == null || titulo.isBlank())
                ? repository.findDisponiveis()
                : repository.findDisponiveisByTitulo(titulo.trim());
        lista.forEach(this::inicializar);
        return lista;
    }

    @Override
    @Transactional
    public List<Vinil> filtrarDisponiveis(TipoFiltroVinil tipo, String valor) {
        LOG.debug("VinilServiceImpl.filtrarDisponiveis: processando operacao");
        if (tipo == null || valor == null || valor.isBlank() || valor.trim().length() > 100) {
            throw new BadRequestException("Informe um tipo de filtro e um valor valido (ate 100 caracteres).");
        }
        String termo = valor.trim();
        List<Vinil> lista = switch (tipo) {
            case COR -> repository.findDisponiveisByCor(validarCor(termo));
            case CANTOR_BANDA -> repository.findDisponiveisByArtista(termo);
            case GENERO -> repository.findDisponiveisByGenero(termo);
        };
        lista.forEach(this::inicializar);
        return lista;
    }

    @Override
    @Transactional
    public List<String> listarOpcoesFiltro(TipoFiltroVinil tipo) {
        if (tipo == null) throw new BadRequestException("Informe o tipo de filtro.");
        return switch (tipo) {
            case COR -> Arrays.stream(CorDisco.values()).map(Enum::name).toList();
            case CANTOR_BANDA -> repository.findArtistasDisponiveis();
            case GENERO -> repository.findGenerosDisponiveis();
        };
    }

    private CorDisco validarCor(String valor) {
        try {
            return CorDisco.valueOf(valor.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Cor de disco invalida. Consulte as opcoes de filtro.");
        }
    }

    @Override
    @Transactional
    public VinilDetalheEcommerceResponseDTO findDetalheEcommerce(Long id) {
        Vinil vinil = repository.findDisponivelById(id);
        if (vinil == null) {
            throw new NotFoundException("Vinil nao encontrado ou indisponivel.");
        }
        // Converte dentro da transacao para acessar cantores e musicas lazy.
        return VinilDetalheEcommerceResponseDTO.fromEntity(vinil, opcoes(vinil));
    }

    @Override
    @Transactional
    public List<VinilOpcaoResponseDTO> findVersoesEcommerce(Long id) {
        Vinil vinil = repository.findById(id);
        if (vinil == null) throw new NotFoundException("Vinil nao encontrado.");
        return opcoes(vinil);
    }

    @Override
    @Transactional
    public List<VinilGrupoResponseDTO> findGruposEcommerce(String titulo) {
        // Uma entrada por álbum que possui ao menos uma edição disponível.
        var grupos = new LinkedHashMap<Long, VinilGrupoResponseDTO>();
        String filtro = titulo == null ? "" : titulo.trim().toLowerCase(Locale.ROOT);
        for (Vinil disponivel : repository.findDisponiveis()) {
            Vinil base = baseDe(disponivel);
            if (grupos.containsKey(base.getId())) continue;
            var opcoes = opcoes(base);
            if (!filtro.isEmpty() && opcoes.stream().noneMatch(o -> o.titulo().toLowerCase(Locale.ROOT).contains(filtro))) continue;
            grupos.put(base.getId(), new VinilGrupoResponseDTO(base.getId(), base.getTitulo(), opcoes));
        }
        return List.copyOf(grupos.values());
    }

    private Vinil baseDe(Vinil vinil) {
        return vinil instanceof VersaoEspecialVinil ve && ve.getVinilBase() != null ? ve.getVinilBase() : vinil;
    }

    private List<VinilOpcaoResponseDTO> opcoes(Vinil vinil) {
        Vinil base = baseDe(vinil);
        var opcoes = new ArrayList<VinilOpcaoResponseDTO>();
        opcoes.add(VinilOpcaoResponseDTO.fromEntity(base));
        // Edições antigas sem vínculo aparecem isoladamente até serem relacionadas pelo admin.
        if (!(base instanceof VersaoEspecialVinil)) {
            for (var ve : versoesRepository.findByVinilBase(base.getId())) {
                opcoes.add(VinilOpcaoResponseDTO.fromEntity(ve));
            }
        }
        return List.copyOf(opcoes);
    }

    private void inicializar(Vinil v) {
        v.getCantores().size();
        v.getMusicas().size();
    }
}
