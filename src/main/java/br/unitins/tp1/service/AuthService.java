package br.unitins.tp1.service;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.LoginResponseDTO;
import br.unitins.tp1.dto.RefreshTokenDTO;
import br.unitins.tp1.model.Perfil;

public interface AuthService {
    LoginResponseDTO loginPorPerfil(LoginDTO dto, Perfil perfilEsperado);
    LoginResponseDTO refresh(RefreshTokenDTO dto);
}
