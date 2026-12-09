package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.EstiloMusicalDTO;
import br.unitins.tp1.model.EstiloMusical;

public interface EstiloMusicalService {
    List<EstiloMusical> findAll();
    EstiloMusical findById(Long id);
    EstiloMusical create(EstiloMusicalDTO dto);
    void update(Long id, EstiloMusicalDTO dto);
    void delete(Long id);
}
