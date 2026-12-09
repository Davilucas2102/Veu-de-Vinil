package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoDTO(
    @NotBlank(message = "O CEP deve ser informado.") @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP invalido.") String cep,
    @NotBlank(message = "O logradouro deve ser informado.") @Size(max = 150) String logradouro,
    @NotBlank(message = "O numero deve ser informado.") @Size(max = 20) String numero,
    @Size(max = 100) String complemento,
    @NotBlank(message = "O bairro deve ser informado.") @Size(max = 80) String bairro,
    @NotBlank(message = "A cidade deve ser informada.") @Size(max = 80) String cidade,
    @Pattern(regexp = "(?i)(?:AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO)", message = "UF invalida.")
    @org.eclipse.microprofile.openapi.annotations.media.Schema(description = "UF. Pode ser omitida se selecionada no parametro estado.", enumeration = {"AC","AL","AP","AM","BA","CE","DF","ES","GO","MA","MT","MS","MG","PA","PB","PR","PE","PI","RJ","RN","RS","RO","RR","SC","SP","SE","TO"}) String estado,
    Boolean principal
) {
    public EnderecoDTO comEstado(br.unitins.tp1.model.UnidadeFederativa selecionada) {
        if (selecionada == null) return this;
        if (estado != null && br.unitins.tp1.model.UnidadeFederativa.validar(estado) != selecionada) {
            throw new jakarta.ws.rs.BadRequestException("UF do corpo diverge da UF selecionada.");
        }
        return new EnderecoDTO(cep, logradouro, numero, complemento, bairro, cidade, selecionada.name(), principal);
    }
}
