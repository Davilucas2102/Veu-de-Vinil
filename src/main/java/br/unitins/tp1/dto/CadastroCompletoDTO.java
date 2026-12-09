package br.unitins.tp1.dto;

import java.time.LocalDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record CadastroCompletoDTO(
    @NotBlank @Size(min = 2, max = 100) String nome,
    @NotBlank @Email @Size(max = 100) String email,
    @NotBlank @Size(min = 6, max = 60) String senha,
    @NotBlank @Pattern(regexp = "[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}") String cpf,
    @NotBlank @Pattern(regexp = "[0-9]{10,11}", message = "Informe DDD e telefone com 10 ou 11 digitos.") String telefone,
    @NotNull @Past LocalDate dataNascimento,
    @NotNull @Valid EnderecoDTO endereco
) {
    public CadastroSimplesDTO dadosBasicos() { return new CadastroSimplesDTO(nome, email, senha); }
    public ComplementoCadastroDTO complemento() { return new ComplementoCadastroDTO(cpf, telefone, dataNascimento, endereco); }
}
