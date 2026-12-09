package br.unitins.tp1.dto;

import java.util.List;

/** Um álbum na vitrine, com suas edições selecionáveis. */
public record VinilGrupoResponseDTO(Long idVinilBase, String titulo, List<VinilOpcaoResponseDTO> versoes) {}
