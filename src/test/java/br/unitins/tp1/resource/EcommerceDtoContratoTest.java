package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.Musica;

/** Verifica o JSON que sera entregue ao consumidor, inclusive objetos aninhados. */
class EcommerceDtoContratoTest {
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private Set<String> campos(JsonNode node) {
        Set<String> resultado = new HashSet<>();
        node.fieldNames().forEachRemaining(resultado::add);
        return resultado;
    }

    @Test void vitrineUsaContratoPublico() {
        var vinil = ResourceTestData.vinil();
        vinil.getCantores().get(0).gerarDataCriacao();
        JsonNode json = mapper.valueToTree(VinilEcommerceResponseDTO.fromEntity(vinil));
        assertEquals(Set.of("id", "titulo", "anoLancamento", "preco", "status", "estoque",
                "estiloMusical", "cantores", "versaoEspecial", "tipoEdicao", "idVinilBase", "corDisco"), campos(json));
        assertEquals(Set.of("nome", "tipo", "pais"), campos(json.get("cantores").get(0)));
        assertEquals("Charli XCX", json.get("cantores").get(0).get("nome").asText());
        assertEquals(4L, json.get("id").asLong());
    }

    @Test void detalheUsaDtosPropriosEmTodosOsObjetosAninhados() {
        var vinil = ResourceTestData.versaoEspecial();
        vinil.setVinilBase(ResourceTestData.vinil());
        Musica musica = new Musica();
        musica.setId(7L);
        musica.setTitulo("Unlock It");
        musica.setFaixa(8);
        musica.setDuracao(233);
        musica.gerarDataCriacao();
        vinil.adicionarMusica(musica);
        JsonNode json = mapper.valueToTree(VinilDetalheEcommerceResponseDTO.fromEntity(vinil));
        assertEquals(Set.of("id", "titulo", "anoLancamento", "preco", "descricao", "codigoBarras",
                "status", "estoque", "estiloMusical", "cantores", "informacaoFisica", "musicas",
                "versaoEspecial", "tipoEdicao", "itemExtra", "idVinilBase", "versoes"), campos(json));
        assertEquals(Set.of("nome", "tipo", "pais"), campos(json.get("cantores").get(0)));
        assertEquals(Set.of("titulo", "faixa", "duracao"), campos(json.get("musicas").get(0)));
        assertEquals(233, json.get("musicas").get(0).get("duracao").asInt());
        assertEquals(Set.of("albumDuplo", "corDisco", "possuiEncarte", "possuiPoster", "gramatura", "tamanho"),
                campos(json.get("informacaoFisica")));
        assertEquals(4L, json.get("idVinilBase").asLong());
        assertEquals(5L, json.get("versoes").get(0).get("id").asLong());
    }

    @Test void cadastroEPerfilNaoExponemDadosAdministrativos() {
        var cliente = ResourceTestData.cliente();
        cliente.gerarDataCriacao();
        JsonNode perfil = mapper.valueToTree(ClienteEcommerceResponseDTO.fromEntity(cliente));
        JsonNode cadastro = mapper.valueToTree(CadastroResponseDTO.fromEntity(cliente));
        assertEquals(Set.of("id", "nome", "email", "cpf", "telefone", "dataNascimento", "cadastroCompleto", "version"), campos(perfil));
        assertEquals(perfil, cadastro.get("cliente"));
        assertEquals(cliente.getVersion(), perfil.get("version").asLong());
        assertEquals("davi@example.com", perfil.get("email").asText());
        assertTrue(cadastro.get("enderecos").isArray());
    }

    @Test void contratosAdministrativosPreservamAuditoria() {
        var vinil = ResourceTestData.vinil();
        vinil.getCantores().get(0).gerarDataCriacao();
        JsonNode admin = mapper.valueToTree(VinilResponseDTO.fromEntity(vinil));
        assertTrue(admin.has("version"));
        assertTrue(admin.has("idUsuario"));
        assertTrue(admin.get("cantores").get(0).has("id"));
        assertTrue(admin.get("cantores").get(0).hasNonNull("dataCriacao"));
        JsonNode cliente = mapper.valueToTree(ClienteResponseDTO.fromEntity(ResourceTestData.cliente()));
        assertTrue(cliente.has("idUsuario"));
        assertTrue(cliente.has("dataAtualizacao"));
    }
}
