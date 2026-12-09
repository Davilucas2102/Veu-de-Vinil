package br.unitins.tp1.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Somente os campos que o cliente pode editar na propria conta. */
public record MeuPerfilUpdateDTO(
    @NotBlank @Size(min = 2, max = 100) String nome,
    @NotBlank @Email @Size(max = 100) String email,
    @Pattern(regexp = "\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "CPF invalido.") String cpf,
    @Pattern(regexp = "[0-9]{10,11}", message = "Informe DDD e telefone com 10 ou 11 digitos.") String telefone,
    @Past LocalDate dataNascimento,
    @jakarta.validation.constraints.PositiveOrZero Long version
) {
    public MeuPerfilUpdateDTO(String nome, String email, String cpf, String telefone, LocalDate dataNascimento) {
        this(nome, email, cpf, telefone, dataNascimento, null);
    }
}
