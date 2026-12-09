package br.unitins.tp1.dto;

import java.math.BigDecimal;
import br.unitins.tp1.model.*;

/** Opção de seleção de edição, com ID próprio para a compra. */
public record VinilOpcaoResponseDTO(Long id, String titulo, String tipoEdicao,
        BigDecimal preco, Integer estoque, StatusVinil status, boolean selecionavel) {
    public static VinilOpcaoResponseDTO fromEntity(Vinil v) {
        String tipo = v instanceof VersaoEspecialVinil ve ? ve.getTipoEdicao() : "Original";
        return new VinilOpcaoResponseDTO(v.getId(), v.getTitulo(), tipo, v.getPreco(),
                v.getEstoque(), v.getStatus(), v.getStatus() == StatusVinil.DISPONIVEL
                        && v.getEstoque() != null && v.getEstoque() > 0);
    }
}
