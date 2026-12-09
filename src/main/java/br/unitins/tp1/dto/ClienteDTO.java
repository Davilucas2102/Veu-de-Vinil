package br.unitins.tp1.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteDTO(
    @NotBlank(message = "O nome deve ser informado.") @Size(min = 2, max = 100) String nome,
    @NotBlank(message = "O email deve ser informado.") @Email(message = "Email invalido.") @Size(max = 100) String email,
    @NotBlank(message = "A senha deve ser informada.") @Size(min = 6, max = 60) String senha,
    @Pattern(regexp = "\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "CPF invalido.") String cpf,
    @Pattern(regexp = "[0-9]{10,11}", message = "Informe DDD e telefone com 10 ou 11 digitos.") String telefone,
    @Past(message = "Data de nascimento deve estar no passado.") LocalDate dataNascimento
) {}
