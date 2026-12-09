package br.unitins.tp1.exception;

import java.util.Comparator;
import java.util.List;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final Logger LOG = Logger.getLogger(ConstraintViolationExceptionMapper.class);
    @Context UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<ViolationDetail> violations = exception.getConstraintViolations().stream()
                .sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
                .map(v -> new ViolationDetail(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        LOG.debug("Requisicao recusada por Bean Validation.");
        return ProblemDetailFactory.build(Response.Status.BAD_REQUEST, "/problems/validation-error",
                "Erro de validacao", "Um ou mais campos da requisicao sao invalidos.", uriInfo, violations);
    }
}
