package br.unitins.tp1.exception;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.ServiceUnavailableException;
import org.junit.jupiter.api.Test;

class ProblemDetailTest {
    @Test void conflitoPossuiStatusETipoPadronizados() {
        var response = new WebApplicationExceptionMapper().toResponse(new ConflictException("Conflito"));
        assertEquals(409, response.getStatus());
        assertEquals("application/problem+json", response.getMediaType().toString());
        var problem = (ProblemDetail) response.getEntity();
        assertEquals(409, problem.status());
        assertEquals("Conflito", problem.detail());
    }

    @Test void erroDeServidorNaoExpoeDetalhesInternos() {
        var response = new WebApplicationExceptionMapper().toResponse(new ServiceUnavailableException("Dado interno"));
        assertEquals(503, response.getStatus());
        assertFalse(((ProblemDetail) response.getEntity()).detail().contains("Dado interno"));
    }

    @Test void conflitoOtimistaRetorna409() {
        var response = new OptimisticLockExceptionMapper().toResponse(new OptimisticLockException());
        assertEquals(409, response.getStatus());
        assertEquals("/problems/concurrency-conflict", ((ProblemDetail) response.getEntity()).type());
    }
}
