package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.PedidoDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;

public interface PedidoService {
    List<PedidoResponseDTO> historico();
    PedidoResponseDTO comprar(PedidoDTO dto);
}
