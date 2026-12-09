package br.unitins.tp1.service;

import br.unitins.tp1.dto.ClienteEcommerceResponseDTO;
import br.unitins.tp1.dto.MeuPerfilUpdateDTO;

public interface MeuPerfilService {
    ClienteEcommerceResponseDTO consultar();
    ClienteEcommerceResponseDTO atualizar(MeuPerfilUpdateDTO dto);
}
