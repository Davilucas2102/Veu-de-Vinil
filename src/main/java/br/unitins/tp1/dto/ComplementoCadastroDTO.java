package br.unitins.tp1.dto;

import java.time.LocalDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record ComplementoCadastroDTO(
    @NotBlank @Pattern(regexp = "[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}") String cpf,
    @NotBlank @Pattern(regexp = "[0-9]{10,11}", message = "Informe DDD e telefone com 10 ou 11 digitos.") String telefone,
    @NotNull @Past LocalDate dataNascimento,
    @NotNull @Valid EnderecoDTO endereco
) {}
