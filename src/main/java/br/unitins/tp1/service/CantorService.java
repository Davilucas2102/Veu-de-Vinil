package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.CantorDTO;
import br.unitins.tp1.model.Cantor;

public interface CantorService {
    List<Cantor> findAll();
    Cantor findById(Long id);
    Cantor create(CantorDTO dto);
    void update(Long id, CantorDTO dto);
    void delete(Long id);
}
