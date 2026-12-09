package br.unitins.tp1.dto;

import br.unitins.tp1.model.Endereco;

public record EnderecoResponseDTO(
    Long id,
    String cep,
    String logradouro,
    String numero,
    String complemento,
    String bairro,
    String cidade,
    String estado,
    Boolean principal
) {
    public static EnderecoResponseDTO fromEntity(Endereco e) {
        return new EnderecoResponseDTO(
            e.getId(),
            e.getCep(),
            e.getLogradouro(),
            e.getNumero(),
            e.getComplemento(),
            e.getBairro(),
            e.getCidade(),
            e.getEstado(),
            e.getPrincipal()
        );
    }
}
