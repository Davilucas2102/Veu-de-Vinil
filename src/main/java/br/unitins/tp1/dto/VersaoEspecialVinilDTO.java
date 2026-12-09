package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;
import br.unitins.tp1.model.StatusVinil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VersaoEspecialVinilDTO(
    @NotBlank(message = "O titulo deve ser informado.") @Size(min = 2, max = 100, message = "O titulo deve ter entre 2 e 100 caracteres.") String titulo,
    @NotNull(message = "O ano de lancamento deve ser informado.") @Min(value = 1900, message = "Ano de lancamento invalido.") @Max(value = 2100, message = "Ano de lancamento invalido.") Integer anoLancamento,
    @NotNull(message = "O preco deve ser informado.") @DecimalMin(value = "0.01", message = "O preco deve ser maior que zero.") @Digits(integer = 8, fraction = 2, message = "Preco deve ter ate 8 digitos inteiros e 2 decimais.") BigDecimal preco,
    @Size(max = 500, message = "A descricao deve ter no maximo 500 caracteres.") String descricao,
    @NotBlank(message = "O codigo de barras deve ser informado.") @Pattern(regexp = "\\d{8,14}", message = "O codigo de barras deve ter de 8 a 14 digitos.") String codigoBarras,
    @NotNull(message = "O status deve ser informado.") StatusVinil status,
    @NotNull(message = "O estoque deve ser informado.") @Min(value = 0, message = "O estoque nao pode ser negativo.") Integer estoque,
    @NotNull(message = "O estilo musical deve ser informado.") @Positive(message = "Estilo musical invalido.") Long idEstiloMusical,
    @NotNull(message = "O usuario deve ser informado.") @Positive(message = "Usuario invalido.") Long idUsuario,
    List<@NotNull @Positive Long> idsCantores,
    @NotNull(message = "As informacoes fisicas devem ser informadas.") @Valid InformacaoFisicaVinilDTO informacaoFisica,
    @NotBlank(message = "O tipo de edicao deve ser informado.") @Size(min = 2, max = 50, message = "O tipo de edicao deve ter entre 2 e 50 caracteres.") String tipoEdicao,
    @Size(max = 200, message = "O item extra deve ter no maximo 200 caracteres.") String itemExtra,
    @NotNull(message = "Selecione o vinil original.") @Positive Long idVinilBase,
    @jakarta.validation.constraints.PositiveOrZero Long version
) implements VinilBaseDTO {
    public VersaoEspecialVinilDTO(String titulo, Integer anoLancamento, BigDecimal preco, String descricao, String codigoBarras, StatusVinil status, Integer estoque, Long idEstiloMusical, Long idUsuario, List<Long> idsCantores, InformacaoFisicaVinilDTO informacaoFisica, String tipoEdicao, String itemExtra, Long idVinilBase) {
        this(titulo, anoLancamento, preco, descricao, codigoBarras, status, estoque, idEstiloMusical, idUsuario, idsCantores, informacaoFisica, tipoEdicao, itemExtra, idVinilBase, null);
    }
}
