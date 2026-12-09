package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import br.unitins.tp1.util.TokenRecuperacaoUtil;
import jakarta.annotation.security.PermitAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecuperacaoSenhaResourceTest {
    @Mock RecuperacaoSenhaService service;
    @InjectMocks AuthResource resource;

    @Test void solicitarRetorna202SemToken() {
        var dto = new EsqueciSenhaDTO("cliente@exemplo.com");
        var resposta = resource.esqueciSenha(dto);
        assertEquals(202, resposta.getStatus());
        assertEquals(java.util.Map.of("mensagem", "Se a conta estiver apta, um codigo sera enviado ao email."), resposta.getEntity());
        verify(service).solicitar(dto);
    }

    @Test void redefinirRetorna204() {
        var dto = new RedefinirSenhaDTO(TokenRecuperacaoUtil.gerar(), "nova123");
        assertEquals(204, resource.redefinirSenha(dto).getStatus());
        verify(service).redefinir(dto);
    }

    @Test void rotasPublicas() throws Exception {
        assertNotNull(AuthResource.class.getMethod("esqueciSenha", EsqueciSenhaDTO.class).getAnnotation(PermitAll.class));
        assertNotNull(AuthResource.class.getMethod("redefinirSenha", RedefinirSenhaDTO.class).getAnnotation(PermitAll.class));
    }
}
