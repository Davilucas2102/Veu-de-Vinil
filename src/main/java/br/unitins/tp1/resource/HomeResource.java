package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;

@Path("/")
public class HomeResource {
    private static final Logger LOG = Logger.getLogger(HomeResource.class);

    @GET
    @PermitAll
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, String> home() {
        LOG.debug("HomeResource.home: solicitacao recebida");
        return Map.of(
            "projeto", "Véu de Vinil",
            "mensagem", "API REST funcionando",
            "documentacao", "/q/swagger-ui"
        );
    }
}
