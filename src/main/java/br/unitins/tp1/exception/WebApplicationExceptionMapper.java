package br.unitins.tp1.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
    private static final Logger LOG = Logger.getLogger(WebApplicationExceptionMapper.class);
    @Context UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException exception) {
        Response original = exception.getResponse();
        int status = original == null ? 500 : original.getStatus();
        // Preserve redirects and other non-error responses untouched.
        if (original != null && status < 400) return original;
        Response.StatusType statusInfo = original == null ? Response.Status.INTERNAL_SERVER_ERROR : original.getStatusInfo();
        String titulo = statusInfo.getReasonPhrase();
        String detalhe = status >= 500 ? "Nao foi possivel concluir a operacao no servidor."
                : exception.getMessage() == null ? titulo : exception.getMessage();
        // Do not log exceptions or payloads from authentication/credential flows.
        if (status >= 500) LOG.errorf("Operacao falhou: HTTP %d (%s)", status, exception.getClass().getSimpleName());
        else if (status == 401 || status == 403 || status == 409) LOG.warnf("Operacao recusada: HTTP %d", status);
        else LOG.debugf("Requisicao recusada: HTTP %d", status);
        ProblemDetail problem = new ProblemDetail("about:blank", titulo, status, detalhe,
                uriInfo == null ? null : uriInfo.getRequestUri().getPath(), null);
        // Preserve authentication challenge, Retry-After, etc., but replace body metadata.
        Response.ResponseBuilder builder = original == null ? Response.status(status) : Response.fromResponse(original);
        return builder.header("Content-Length", null).header("Content-Encoding", null)
                .type(ProblemDetailFactory.PROBLEM_JSON).entity(problem).build();
    }
}
