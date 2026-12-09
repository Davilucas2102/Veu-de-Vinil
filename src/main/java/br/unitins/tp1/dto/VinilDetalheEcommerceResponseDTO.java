package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.model.VersaoEspecialVinil;
import br.unitins.tp1.model.Vinil;

/**
 * DTO completo de vinil para a pagina de detalhes do e-commerce (sem dados internos de usuario admin).
 */
public record VinilDetalheEcommerceResponseDTO(
    Long id,
    String titulo,
    Integer anoLancamento,
    BigDecimal preco,
    String descricao,
    String codigoBarras,
    StatusVinil status,
    Integer estoque,
    String estiloMusical,
    List<CantorEcommerceResponseDTO> cantores,
    InformacaoFisicaEcommerceResponseDTO informacaoFisica,
    List<MusicaEcommerceResponseDTO> musicas,
    boolean versaoEspecial,
    String tipoEdicao,
    String itemExtra,
    Long idVinilBase,
    List<VinilOpcaoResponseDTO> versoes
) {
    public static VinilDetalheEcommerceResponseDTO fromEntity(Vinil v) {
        return fromEntity(v, List.of(VinilOpcaoResponseDTO.fromEntity(v)));
    }

    public static VinilDetalheEcommerceResponseDTO fromEntity(Vinil v, List<VinilOpcaoResponseDTO> versoes) {
        boolean especial = v instanceof VersaoEspecialVinil;
        String tipoEdicao = null;
        String itemExtra = null;
        if (v instanceof VersaoEspecialVinil ve) {
            tipoEdicao = ve.getTipoEdicao();
            itemExtra = ve.getItemExtra();
        }
        return new VinilDetalheEcommerceResponseDTO(
            v.getId(),
            v.getTitulo(),
            v.getAnoLancamento(),
            v.getPreco(),
            v.getDescricao(),
            v.getCodigoBarras(),
            v.getStatus(),
            v.getEstoque(),
            v.getEstiloMusical().getNome(),
            v.getCantores().stream().map(CantorEcommerceResponseDTO::fromEntity).toList(),
            InformacaoFisicaEcommerceResponseDTO.fromEntity(v.getInformacaoFisica()),
            v.getMusicas().stream().map(MusicaEcommerceResponseDTO::fromEntity).toList(),
            especial,
            tipoEdicao,
            itemExtra,
            v.getIdVinilBase(),
            versoes
        );
    }
}
