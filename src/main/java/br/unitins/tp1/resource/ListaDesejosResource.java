package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.service.ListaDesejosService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cliente/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class ListaDesejosResource {
    private static final Logger LOG = Logger.getLogger(ListaDesejosResource.class);
    @Inject
    ListaDesejosService service;

    @GET
    public Response listar() {
        LOG.debug("ListaDesejosResource.listar: solicitacao recebida");
        return Response.ok(service.listar()).build();
    }

    @POST
    @Path("/{idVinil}")
    public Response adicionar(@PathParam("idVinil") Long idVinil) {
        LOG.info("ListaDesejosResource.adicionar: solicitacao recebida");
        service.adicionar(idVinil);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{idVinil}")
    public Response remover(@PathParam("idVinil") Long idVinil) {
        LOG.info("ListaDesejosResource.remover: solicitacao recebida");
        service.remover(idVinil);
        return Response.noContent().build();
    }
}
