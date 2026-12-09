package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

class HomeResourceTest {

    @Test
    void homeRetornaMensagemDaApi() {
        Map<String, String> resposta = new HomeResource().home();
        assertEquals("Véu de Vinil", resposta.get("projeto"));
        assertEquals("API REST funcionando", resposta.get("mensagem"));
        assertEquals("/q/swagger-ui", resposta.get("documentacao"));
        assertTrue(resposta.size() >= 3);
    }
}
