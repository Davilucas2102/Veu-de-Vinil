package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlteracaoSenhaDTO;
import br.unitins.tp1.service.AlteracaoSenhaService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cliente/me/senha")
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class AlteracaoSenhaResource {
    private static final Logger LOG = Logger.getLogger(AlteracaoSenhaResource.class);
    @Inject AlteracaoSenhaService service;

    @PUT
    public Response alterar(@NotNull @Valid AlteracaoSenhaDTO dto) {
        LOG.info("AlteracaoSenhaResource.alterar: solicitacao recebida");
        service.alterar(dto);
        return Response.noContent().build();
    }
}
