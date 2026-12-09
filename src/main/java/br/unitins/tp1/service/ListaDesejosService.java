package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.VinilEcommerceResponseDTO;

public interface ListaDesejosService {
    List<VinilEcommerceResponseDTO> listar();
    void adicionar(Long idVinil);
    void remover(Long idVinil);
}
