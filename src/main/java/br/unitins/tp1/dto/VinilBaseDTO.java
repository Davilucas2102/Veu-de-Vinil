package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.model.StatusVinil;

/**
 * Campos comuns de Vinil e VersaoEspecialVinil (a versao especial herda de Vinil no UML).
 * Assim o mesmo codigo preenche a entidade nos dois casos.
 */
public interface VinilBaseDTO {
    String titulo();
    Integer anoLancamento();
    BigDecimal preco();
    String descricao();
    String codigoBarras();
    StatusVinil status();
    Integer estoque();
    Long idEstiloMusical();
    Long idUsuario();
    List<Long> idsCantores();
    InformacaoFisicaVinilDTO informacaoFisica();
}
