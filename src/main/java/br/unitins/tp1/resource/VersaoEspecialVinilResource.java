package br.unitins.tp1.resource;

import org.jboss.logging.Logger;
import br.unitins.tp1.dto.VersaoEspecialVinilDTO;
import br.unitins.tp1.dto.VinilResponseDTO;
import br.unitins.tp1.service.VersaoEspecialVinilService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("/vinis/versoes-especiais")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VersaoEspecialVinilResource {
    private static final Logger LOG = Logger.getLogger(VersaoEspecialVinilResource.class);
    @Inject VersaoEspecialVinilService service;

    @GET
    public Response listar() {
        LOG.debug("VersaoEspecialVinilResource.listar: solicitacao recebida");
        return Response.ok(service.findAll().stream().map(VinilResponseDTO::fromEntity).toList()).build();
    }

    @GET @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        LOG.debug("VersaoEspecialVinilResource.buscar: solicitacao recebida");
        return Response.ok(VinilResponseDTO.fromEntity(service.findById(id))).build();
    }

    @POST
    public Response inserir(@NotNull @Valid VersaoEspecialVinilDTO dto) {
        LOG.info("VersaoEspecialVinilResource.inserir: solicitacao recebida");
        return Response.status(Response.Status.CREATED).entity(VinilResponseDTO.fromEntity(service.create(dto))).build();
    }

    @PUT @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull @Valid VersaoEspecialVinilDTO dto) {
        LOG.info("VersaoEspecialVinilResource.atualizar: solicitacao recebida");
        service.update(id, dto);
        return Response.noContent().build();
    }

    @DELETE @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.info("VersaoEspecialVinilResource.excluir: solicitacao recebida");
        service.delete(id);
        return Response.noContent().build();
    }
}
