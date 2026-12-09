package br.unitins.tp1.resource;

import org.jboss.logging.Logger;
import br.unitins.tp1.dto.VinilDTO;
import br.unitins.tp1.dto.VinilResponseDTO;
import br.unitins.tp1.service.VinilService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("/vinis")
@RolesAllowed("ADMIN")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VinilResource {
    private static final Logger LOG = Logger.getLogger(VinilResource.class);
    @Inject VinilService service;

    @GET
    public Response listar() {
        LOG.debug("VinilResource.listar: solicitacao recebida");
        return Response.ok(service.findAll().stream().map(VinilResponseDTO::fromEntity).toList()).build();
    }

    @GET @Path("/originais")
    public Response originais() {
        LOG.debug("VinilResource.originais: solicitacao recebida");
        return Response.ok(service.findAll().stream()
                .filter(v -> !(v instanceof br.unitins.tp1.model.VersaoEspecialVinil))
                .map(br.unitins.tp1.dto.VinilOpcaoResponseDTO::fromEntity).toList()).build();
    }

    @GET @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        LOG.debug("VinilResource.buscar: solicitacao recebida");
        return Response.ok(VinilResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET @Path("/search")
    public Response porTitulo(@QueryParam("titulo") String titulo) {
        LOG.debug("VinilResource.porTitulo: solicitacao recebida");
        if (titulo == null || titulo.isBlank()) {
            throw new BadRequestException("Informe o parametro titulo.");
        }
        return Response.ok(service.findByTitulo(titulo).stream().map(VinilResponseDTO::fromEntity).toList()).build();
    }

    @GET @Path("/cantor/{id}")
    public Response porCantor(@PathParam("id") Long id) {
        LOG.debug("VinilResource.porCantor: solicitacao recebida");
        return Response.ok(service.findByCantor(id).stream().map(VinilResponseDTO::fromEntity).toList()).build();
    }

    @GET @Path("/estilo/{id}")
    public Response porEstilo(@PathParam("id") Long id) {
        LOG.debug("VinilResource.porEstilo: solicitacao recebida");
        return Response.ok(service.findByEstiloMusical(id).stream().map(VinilResponseDTO::fromEntity).toList()).build();
    }

    @POST
    public Response inserir(@NotNull @Valid VinilDTO dto) {
        LOG.info("VinilResource.inserir: solicitacao recebida");
        return Response.status(Response.Status.CREATED).entity(VinilResponseDTO.fromEntity(service.create(dto))).build();
    }

    @PUT @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull @Valid VinilDTO dto) {
        LOG.info("VinilResource.atualizar: solicitacao recebida");
        service.update(id, dto);
        return Response.noContent().build();
    }

    @DELETE @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.info("VinilResource.excluir: solicitacao recebida");
        service.delete(id);
        return Response.noContent().build();
    }
}
