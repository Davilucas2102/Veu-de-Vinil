package br.unitins.tp1.service;

import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;

public interface RecuperacaoSenhaService {
    void solicitar(EsqueciSenhaDTO dto);
    void redefinir(RedefinirSenhaDTO dto);
}
