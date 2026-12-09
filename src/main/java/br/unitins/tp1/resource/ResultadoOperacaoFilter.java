package br.unitins.tp1.resource;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/** Registra somente o nome do endpoint e o status HTTP, nunca os corpos ou headers. */
@Provider
public class ResultadoOperacaoFilter implements ContainerResponseFilter {
    private static final Logger LOG = Logger.getLogger(ResultadoOperacaoFilter.class);
    @Context ResourceInfo recurso;

    @Override
    public void filter(ContainerRequestContext request, ContainerResponseContext response) {
        if (recurso == null || recurso.getResourceClass() == null || recurso.getResourceMethod() == null) return;
        int status = response.getStatus();
        LOG.log(nivel(status), mensagem(recurso, status));
    }

    static Logger.Level nivel(int status) {
        if (status >= 500) return Logger.Level.ERROR;
        if (status >= 400) return Logger.Level.WARN;
        return Logger.Level.INFO;
    }

    // Usa exclusivamente metadados fixos do Resource, sem URI, query, headers ou corpo.
    static String mensagem(ResourceInfo recurso, int status) {
        return recurso.getResourceClass().getSimpleName() + "." + recurso.getResourceMethod().getName()
                + ": HTTP " + status;
    }
}
