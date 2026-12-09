package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.dto.ClienteUpdateDTO;
import br.unitins.tp1.service.ClienteService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/clientes")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {
    private static final Logger LOG = Logger.getLogger(ClienteResource.class);

    @Inject
    ClienteService service;

    @GET
    public Response listar() {
        LOG.debug("ClienteResource.listar: solicitacao recebida");
        return Response.ok(service.findAll().stream().map(ClienteResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        LOG.debug("ClienteResource.buscar: solicitacao recebida");
        return Response.ok(ClienteResponseDTO.fromEntity(service.findById(id))).build();
    }

    @POST
    public Response inserir(@NotNull @Valid ClienteDTO dto) {
        LOG.info("ClienteResource.inserir: solicitacao recebida");
        return Response.status(Response.Status.CREATED)
                .entity(ClienteResponseDTO.fromEntity(service.create(dto)))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull @Valid ClienteUpdateDTO dto) {
        LOG.info("ClienteResource.atualizar: solicitacao recebida");
        service.update(id, dto);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.info("ClienteResource.excluir: solicitacao recebida");
        service.delete(id);
        return Response.noContent().build();
    }
}
