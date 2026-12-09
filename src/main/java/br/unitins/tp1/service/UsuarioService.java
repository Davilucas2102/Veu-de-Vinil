package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import br.unitins.tp1.model.Usuario;

public interface UsuarioService {
    List<Usuario> findAll();
    Usuario findById(Long id);
    Usuario create(UsuarioDTO dto);
    void update(Long id, UsuarioUpdateDTO dto);
    void delete(Long id);
}
