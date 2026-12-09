package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.VersaoEspecialVinil;
import br.unitins.tp1.model.Vinil;

/**
 * DTO enxuto para listagem/busca de vinis na vitrine do e-commerce.
 */
public record VinilEcommerceResponseDTO(
    Long id,
    String titulo,
    Integer anoLancamento,
    BigDecimal preco,
    StatusVinil status,
    Integer estoque,
    String estiloMusical,
    List<CantorEcommerceResponseDTO> cantores,
    boolean versaoEspecial,
    String tipoEdicao,
    Long idVinilBase,
    CorDisco corDisco
) {
    public static VinilEcommerceResponseDTO fromEntity(Vinil v) {
        boolean especial = v instanceof VersaoEspecialVinil;
        String tipoEdicao = (v instanceof VersaoEspecialVinil ve) ? ve.getTipoEdicao() : null;
        return new VinilEcommerceResponseDTO(
            v.getId(),
            v.getTitulo(),
            v.getAnoLancamento(),
            v.getPreco(),
            v.getStatus(),
            v.getEstoque(),
            v.getEstiloMusical().getNome(),
            v.getCantores().stream().map(CantorEcommerceResponseDTO::fromEntity).toList(),
            especial,
            tipoEdicao,
            v.getIdVinilBase(),
            v.getInformacaoFisica() == null ? null : v.getInformacaoFisica().getCorDisco()
        );
    }
}
