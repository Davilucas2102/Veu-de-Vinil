package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.EnderecoResponseDTO;

public interface EnderecoService {
    List<EnderecoResponseDTO> listarDoClienteLogado();
}
