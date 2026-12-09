package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.UnidadeFederativa;
import br.unitins.tp1.service.CadastroEcommerceService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/ecommerce/cadastro")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CadastroEcommerceResource {
    private static final Logger LOG = Logger.getLogger(CadastroEcommerceResource.class);
    @Inject CadastroEcommerceService service;

    @POST
    @Path("/simples")
    @PermitAll
    public Response simples(@NotNull @Valid CadastroSimplesDTO dto) {
        LOG.info("CadastroEcommerceResource.simples: solicitacao recebida");
        return Response.status(Response.Status.CREATED).entity(service.simples(dto)).build();
    }

    @POST
    @Path("/completo")
    @PermitAll
    public Response completo(@QueryParam("estado") UnidadeFederativa estado, @NotNull @Valid CadastroCompletoDTO dto) {
        LOG.info("CadastroEcommerceResource.completo: solicitacao recebida");
        if (estado != null) dto = new CadastroCompletoDTO(dto.nome(), dto.email(), dto.senha(), dto.cpf(),
                dto.telefone(), dto.dataNascimento(), dto.endereco().comEstado(estado));
        return Response.status(Response.Status.CREATED).entity(service.completo(dto)).build();
    }

    @PUT
    @Path("/complementar")
    @RolesAllowed("CLIENTE")
    public Response complementar(@QueryParam("estado") UnidadeFederativa estado, @NotNull @Valid ComplementoCadastroDTO dto) {
        LOG.info("CadastroEcommerceResource.complementar: solicitacao recebida");
        if (estado != null) dto = new ComplementoCadastroDTO(dto.cpf(), dto.telefone(), dto.dataNascimento(),
                dto.endereco().comEstado(estado));
        return Response.ok(service.complementar(dto)).build();
    }
}
