package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import java.util.Map;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import jakarta.validation.constraints.NotNull;
import br.unitins.tp1.dto.RefreshTokenDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.service.AuthService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    private static final Logger LOG = Logger.getLogger(AuthResource.class);

    @Inject
    AuthService authService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @POST
    @Path("/login/admin")
    @org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Login administrativo")
    @PermitAll
    public Response loginAdmin(@NotNull @Valid LoginDTO dto) {
        LOG.info("AuthResource.loginAdmin: solicitacao recebida");
        return Response.ok(authService.loginPorPerfil(dto, Perfil.ADMIN)).build();
    }

    @POST
    @Path("/login/cliente")
    @org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Login do cliente")
    @PermitAll
    public Response loginCliente(@NotNull @Valid LoginDTO dto) {
        LOG.info("AuthResource.loginCliente: solicitacao recebida");
        return Response.ok(authService.loginPorPerfil(dto, Perfil.CLIENTE)).build();
    }

    @POST
    @Path("/refresh")
    @PermitAll
    public Response refresh(@NotNull @Valid RefreshTokenDTO dto) {
        LOG.info("AuthResource.refresh: solicitacao recebida");
        return Response.ok(authService.refresh(dto)).build();
    }

    @GET
    @Path("/me")
    @Authenticated
    public Response me() {
        LOG.debug("AuthResource.me: solicitacao recebida");
        return Response.ok(UsuarioResponseDTO.fromEntity(usuarioAutenticadoService.getUsuarioLogado())).build();
    }
    @Inject
    RecuperacaoSenhaService recuperacaoSenhaService;

    @POST
    @Path("/esqueci-senha")
    @PermitAll
    public Response esqueciSenha(@NotNull @Valid EsqueciSenhaDTO dto) {
        LOG.info("AuthResource.esqueciSenha: solicitacao recebida");
        recuperacaoSenhaService.solicitar(dto);
        return Response.accepted(Map.of("mensagem", "Se a conta estiver apta, um codigo sera enviado ao email.")).build();
    }

    @POST
    @Path("/redefinir-senha")
    @PermitAll
    public Response redefinirSenha(@NotNull @Valid RedefinirSenhaDTO dto) {
        LOG.info("AuthResource.redefinirSenha: solicitacao recebida");
        recuperacaoSenhaService.redefinir(dto);
        return Response.noContent().build();
    }
}
