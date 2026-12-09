package br.unitins.tp1.dto;

import br.unitins.tp1.model.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateDTO(
    @NotBlank(message = "O nome deve ser informado.") @Size(min = 2, max = 100) String nome,
    @NotBlank(message = "O email deve ser informado.") @Email(message = "Email invalido.") @Size(max = 100) String email,
    @Size(max = 60) String cargo,
    Perfil perfil,
    Boolean ativo,
    @jakarta.validation.constraints.PositiveOrZero Long version
) {
    public UsuarioUpdateDTO(String nome, String email, String cargo, Perfil perfil, Boolean ativo) {
        this(nome, email, cargo, perfil, ativo, null);
    }
}
