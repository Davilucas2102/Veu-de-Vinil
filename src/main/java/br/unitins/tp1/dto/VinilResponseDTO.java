package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.model.VersaoEspecialVinil;
import br.unitins.tp1.model.Vinil;

/**
 * Resposta administrativa usada para Vinil e VersaoEspecialVinil.
 * tipoEdicao e itemExtra so vem preenchidos quando versaoEspecial = true.
 */
public record VinilResponseDTO(
    Long id,
    String titulo,
    Integer anoLancamento,
    BigDecimal preco,
    String descricao,
    String codigoBarras,
    StatusVinil status,
    Integer estoque,
    Long idEstiloMusical,
    String estiloMusical,
    Long idUsuario,
    String usuario,
    List<CantorResponseDTO> cantores,
    InformacaoFisicaVinilDTO informacaoFisica,
    List<MusicaResponseDTO> musicas,
    boolean versaoEspecial,
    String tipoEdicao,
    String itemExtra, Long idVinilBase, long version, java.time.LocalDateTime dataCriacao, java.time.LocalDateTime dataAtualizacao) {
    public static VinilResponseDTO fromEntity(Vinil v) {
        boolean especial = v instanceof VersaoEspecialVinil;
        String tipoEdicao = null;
        String itemExtra = null;
        if (v instanceof VersaoEspecialVinil ve) {
            tipoEdicao = ve.getTipoEdicao();
            itemExtra = ve.getItemExtra();
        }
        return new VinilResponseDTO(
            v.getId(),
            v.getTitulo(),
            v.getAnoLancamento(),
            v.getPreco(),
            v.getDescricao(),
            v.getCodigoBarras(),
            v.getStatus(),
            v.getEstoque(),
            v.getEstiloMusical().getId(),
            v.getEstiloMusical().getNome(),
            v.getUsuario().getId(),
            v.getUsuario().getNome(),
            v.getCantores().stream().map(CantorResponseDTO::fromEntity).toList(),
            InformacaoFisicaVinilDTO.fromEntity(v.getInformacaoFisica()),
            v.getMusicas().stream().map(MusicaResponseDTO::fromEntity).toList(),
            especial,
            tipoEdicao,
            itemExtra, v.getIdVinilBase(), v.getVersion(), v.getDataCriacao(), v.getDataAtualizacao());
    }
}
