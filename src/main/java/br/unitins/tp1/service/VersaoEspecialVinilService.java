package br.unitins.tp1.service;
import java.util.List;
import br.unitins.tp1.dto.VersaoEspecialVinilDTO;
import br.unitins.tp1.model.VersaoEspecialVinil;
public interface VersaoEspecialVinilService {
    VersaoEspecialVinil create(VersaoEspecialVinilDTO dto);
    void update(Long id, VersaoEspecialVinilDTO dto);
    void delete(Long id);
    VersaoEspecialVinil findById(Long id);
    List<VersaoEspecialVinil> findAll();
}
