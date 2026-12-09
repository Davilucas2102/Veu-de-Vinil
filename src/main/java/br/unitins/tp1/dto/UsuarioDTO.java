package br.unitins.tp1.dto;

import br.unitins.tp1.model.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioDTO(
    @NotBlank(message = "O nome deve ser informado.") @Size(min = 2, max = 100) String nome,
    @NotBlank(message = "O email deve ser informado.") @Email(message = "Email invalido.") @Size(max = 100) String email,
    @NotBlank(message = "A senha deve ser informada.") @Size(min = 6, max = 60, message = "A senha deve ter entre 6 e 60 caracteres.") String senha,
    @Size(max = 60) String cargo,
    Perfil perfil,
    Boolean ativo
) {}
