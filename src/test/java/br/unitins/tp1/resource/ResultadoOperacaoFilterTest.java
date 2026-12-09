package br.unitins.tp1.resource;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ResourceInfo;
import org.jboss.logging.Logger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResultadoOperacaoFilterTest {
    @Test void classificaStatusNosNiveisAdequados() {
        for (int status : new int[]{200, 201, 204, 302})
            assertEquals(Logger.Level.INFO, ResultadoOperacaoFilter.nivel(status));
        for (int status : new int[]{400, 401, 403, 404, 409})
            assertEquals(Logger.Level.WARN, ResultadoOperacaoFilter.nivel(status));
        for (int status : new int[]{500, 503})
            assertEquals(Logger.Level.ERROR, ResultadoOperacaoFilter.nivel(status));
    }

    @Test void registraApenasMetadadosDaOperacaoSemLerDadosDaRequisicao() throws Exception {
        ResultadoOperacaoFilter filtro = new ResultadoOperacaoFilter();
        filtro.recurso = mock(ResourceInfo.class);
        doReturn(AuthResource.class).when(filtro.recurso).getResourceClass();
        when(filtro.recurso.getResourceMethod()).thenReturn(AuthResource.class.getMethod("loginCliente", br.unitins.tp1.dto.LoginDTO.class));
        ContainerRequestContext request = mock(ContainerRequestContext.class);
        ContainerResponseContext response = mock(ContainerResponseContext.class);
        when(response.getStatus()).thenReturn(401);
        assertEquals("AuthResource.loginCliente: HTTP 401", ResultadoOperacaoFilter.mensagem(filtro.recurso, 401));
        filtro.filter(request, response);
        verifyNoInteractions(request);
        verify(response).getStatus();
        verifyNoMoreInteractions(response);
    }
}
