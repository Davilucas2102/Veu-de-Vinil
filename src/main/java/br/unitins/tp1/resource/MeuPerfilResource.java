package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MeuPerfilUpdateDTO;
import br.unitins.tp1.service.MeuPerfilService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cliente/me")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class MeuPerfilResource {
    private static final Logger LOG = Logger.getLogger(MeuPerfilResource.class);
    @Inject MeuPerfilService service;

    @GET
    public Response consultar() {
        LOG.debug("MeuPerfilResource.consultar: solicitacao recebida");
        return Response.ok(service.consultar()).build();
    }

    @PUT
    public Response atualizar(@NotNull @Valid MeuPerfilUpdateDTO dto) {
        LOG.info("MeuPerfilResource.atualizar: solicitacao recebida");
        return Response.ok(service.atualizar(dto)).build();
    }
}
