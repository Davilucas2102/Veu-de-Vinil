package br.unitins.tp1.service;

import br.unitins.tp1.dto.*;

public interface CadastroEcommerceService {
    CadastroResponseDTO simples(CadastroSimplesDTO dto);
    CadastroResponseDTO completo(CadastroCompletoDTO dto);
    CadastroResponseDTO complementar(ComplementoCadastroDTO dto);
}
