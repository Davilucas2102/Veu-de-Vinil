package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.MusicaDTO;
import br.unitins.tp1.model.Musica;

public interface MusicaService {
    List<Musica> findAll();
    Musica findById(Long id);
    List<Musica> findByVinil(Long idVinil);
    List<Musica> findByTitulo(String titulo);
    Musica create(MusicaDTO dto);
    void update(Long id, MusicaDTO dto);
    void delete(Long id);
}
