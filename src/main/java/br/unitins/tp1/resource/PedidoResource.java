package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import java.util.List;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.dto.PedidoDTO;
import br.unitins.tp1.service.PedidoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class PedidoResource {
    private static final Logger LOG = Logger.getLogger(PedidoResource.class);
    @Inject PedidoService service;

    @GET
    @Path("/historico")
    public List<PedidoResponseDTO> historico() {
        LOG.debug("PedidoResource.historico: solicitacao recebida");
        return service.historico();
    }

    @POST
    public Response comprar(@NotNull @Valid PedidoDTO dto) {
        LOG.info("PedidoResource.comprar: solicitacao recebida");
        return Response.status(Response.Status.CREATED).entity(service.comprar(dto)).build();
    }
}
