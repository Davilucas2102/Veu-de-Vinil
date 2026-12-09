package br.unitins.tp1.dto;

import java.util.List;
import br.unitins.tp1.model.Cliente;

public record CadastroResponseDTO(ClienteEcommerceResponseDTO cliente, List<EnderecoResponseDTO> enderecos) {
    public static CadastroResponseDTO fromEntity(Cliente cliente) {
        return new CadastroResponseDTO(ClienteEcommerceResponseDTO.fromEntity(cliente),
                cliente.getEnderecos().stream().map(EnderecoResponseDTO::fromEntity).toList());
    }
}
