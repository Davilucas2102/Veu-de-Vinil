package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteUpdateDTO;
import br.unitins.tp1.model.Cliente;

public interface ClienteService {
    List<Cliente> findAll();
    Cliente findById(Long id);
    Cliente create(ClienteDTO dto);
    void update(Long id, ClienteUpdateDTO dto);
    void delete(Long id);
}
