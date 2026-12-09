package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import java.util.List;

import br.unitins.tp1.dto.VinilEcommerceResponseDTO;
import br.unitins.tp1.service.VinilService;
import br.unitins.tp1.model.TipoFiltroVinil;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Endpoints publicos de consulta do catalogo do e-commerce. */
@Path("/ecommerce/vinis")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class EcommerceResource {
    private static final Logger LOG = Logger.getLogger(EcommerceResource.class);

    @Inject
    VinilService service;

    /** Lista somente vinis disponiveis e com estoque; permite filtrar pelo titulo. */
    @GET
    public Response listar(@QueryParam("titulo") String titulo) {
        LOG.debug("EcommerceResource.listar: solicitacao recebida");
        List<VinilEcommerceResponseDTO> vinis = service.findDisponiveis(titulo)
                .stream()
                .map(VinilEcommerceResponseDTO::fromEntity)
                .toList();
        return Response.ok(vinis).build();
    }

    /** Opções válidas do filtro: cores do enum ou nomes cadastrados no catálogo disponível. */
    @GET
    @Path("/filtros")
    public Response filtros(@QueryParam("tipoFiltro") @NotNull
            @Parameter(description = "Selecione COR, CANTOR_BANDA ou GENERO", required = true) TipoFiltroVinil tipo) {
        LOG.debug("EcommerceResource.filtros: solicitacao recebida");
        return Response.ok(service.listarOpcoesFiltro(tipo)).build();
    }

    /** Pesquisa por um tipo de filtro selecionado no Swagger. */
    @GET
    @Path("/filtrar")
    public Response filtrar(@QueryParam("tipoFiltro") @NotNull
            @Parameter(description = "Selecione o tipo de filtro", required = true) TipoFiltroVinil tipo,
            @QueryParam("valor") @NotBlank @Size(max = 100)
            @Parameter(description = "Valor retornado por GET /ecommerce/vinis/filtros", required = true) String valor) {
        LOG.debug("EcommerceResource.filtrar: solicitacao recebida");
        return Response.ok(service.filtrarDisponiveis(tipo, valor).stream()
                .map(VinilEcommerceResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/grupos")
    @jakarta.annotation.security.PermitAll
    public Response grupos(@QueryParam("titulo") String titulo) {
        LOG.debug("EcommerceResource.grupos: solicitacao recebida");
        return Response.ok(service.findGruposEcommerce(titulo)).build();
    }

    @GET
    @Path("/{id}/versoes")
    @jakarta.annotation.security.PermitAll
    public Response versoes(@PathParam("id") Long id) {
        LOG.debug("EcommerceResource.versoes: solicitacao recebida");
        return Response.ok(service.findVersoesEcommerce(id)).build();
    }

    /** Consulta os detalhes de um vinil disponivel no catalogo pelo ID. */
    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debug("EcommerceResource.buscarPorId: solicitacao recebida");
        return Response.ok(service.findDetalheEcommerce(id)).build();
    }
}
