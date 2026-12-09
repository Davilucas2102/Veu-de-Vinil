package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MusicaDTO;
import br.unitins.tp1.dto.MusicaResponseDTO;
import br.unitins.tp1.service.MusicaService;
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

@Path("/musicas")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MusicaResource {
    private static final Logger LOG = Logger.getLogger(MusicaResource.class);

    @Inject
    MusicaService service;

    @GET
    public Response listar() {
        LOG.debug("MusicaResource.listar: solicitacao recebida");
        return Response.ok(service.findAll().stream().map(MusicaResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        LOG.debug("MusicaResource.buscar: solicitacao recebida");
        return Response.ok(MusicaResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/vinil/{idVinil}")
    public Response porVinil(@PathParam("idVinil") Long idVinil) {
        LOG.debug("MusicaResource.porVinil: solicitacao recebida");
        return Response.ok(service.findByVinil(idVinil).stream().map(MusicaResponseDTO::fromEntity).toList()).build();
    }

    @POST
    public Response inserir(@NotNull @Valid MusicaDTO dto) {
        LOG.info("MusicaResource.inserir: solicitacao recebida");
        return Response.status(Response.Status.CREATED)
                .entity(MusicaResponseDTO.fromEntity(service.create(dto)))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull @Valid MusicaDTO dto) {
        LOG.info("MusicaResource.atualizar: solicitacao recebida");
        service.update(id, dto);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.info("MusicaResource.excluir: solicitacao recebida");
        service.delete(id);
        return Response.noContent().build();
    }
}
