package br.unitins.tp1.service;
import java.util.List;
import br.unitins.tp1.dto.VinilDTO;
import br.unitins.tp1.dto.VinilOpcaoResponseDTO;
import br.unitins.tp1.dto.VinilGrupoResponseDTO;
import br.unitins.tp1.dto.VinilDetalheEcommerceResponseDTO;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.model.TipoFiltroVinil;

// create/update/delete correspondem a adicionarVinil/atualizarVinil/excluirVinil do diagrama de classes
public interface VinilService {
    Vinil create(VinilDTO dto);
    void update(Long id, VinilDTO dto);
    void delete(Long id);
    Vinil findById(Long id);
    List<Vinil> findAll();
    List<Vinil> findByTitulo(String titulo);
    List<Vinil> findByCantor(Long id);
    List<Vinil> findByEstiloMusical(Long id);
    List<Vinil> findDisponiveis(String titulo);
    List<Vinil> filtrarDisponiveis(TipoFiltroVinil tipo, String valor);
    List<String> listarOpcoesFiltro(TipoFiltroVinil tipo);
    VinilDetalheEcommerceResponseDTO findDetalheEcommerce(Long id);
    List<VinilOpcaoResponseDTO> findVersoesEcommerce(Long id);
    List<VinilGrupoResponseDTO> findGruposEcommerce(String titulo);
}
