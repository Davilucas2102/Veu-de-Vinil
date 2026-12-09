package br.unitins.tp1.exception;

import io.quarkus.hibernate.validator.runtime.jaxrs.ResteasyReactiveViolationException;
import jakarta.annotation.Priority;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Uniformiza tambem a excecao especifica de validacao de entrada do Quarkus REST. */
@Provider
@Priority(1)
public class RestValidationExceptionMapper implements ExceptionMapper<ResteasyReactiveViolationException> {
    @Context UriInfo uriInfo;

    @Override
    public Response toResponse(ResteasyReactiveViolationException exception) {
        ConstraintViolationExceptionMapper mapper = new ConstraintViolationExceptionMapper();
        mapper.uriInfo = uriInfo;
        return mapper.toResponse(exception);
    }
}
