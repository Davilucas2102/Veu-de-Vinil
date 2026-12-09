package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.service.EnderecoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cliente/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class EnderecoResource {
    private static final Logger LOG = Logger.getLogger(EnderecoResource.class);
    @Inject EnderecoService service;

    @GET
    public Response listar() {
        LOG.debug("EnderecoResource.listar: solicitacao recebida");
        return Response.ok(service.listarDoClienteLogado()).build();
    }
}
