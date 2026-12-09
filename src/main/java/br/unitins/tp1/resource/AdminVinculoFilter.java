package br.unitins.tp1.resource;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.Priority;
import jakarta.annotation.security.RolesAllowed;
import org.jboss.logging.Logger;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;

/** Confere a autorizacao atual no banco, mesmo se o JWT ainda tiver uma role antiga. */
@Provider
@Priority(Priorities.AUTHORIZATION)
public class AdminVinculoFilter implements ContainerRequestFilter {
    private static final Logger LOG = Logger.getLogger(AdminVinculoFilter.class);
    @Context ResourceInfo recurso;
    @Inject UsuarioAutenticadoService autenticado;

    @Override
    public void filter(ContainerRequestContext request) {
        if (recurso == null || recurso.getResourceMethod() == null || recurso.getResourceClass() == null) return;
        RolesAllowed roles = recurso.getResourceMethod().getAnnotation(RolesAllowed.class);
        if (roles == null) roles = recurso.getResourceClass().getAnnotation(RolesAllowed.class);
        if (roles != null && java.util.Arrays.asList(roles.value()).contains("ADMIN")) {
            if (autenticado.getUsuarioLogado().getPerfil() != Perfil.ADMIN) {
                LOG.warn("Acesso administrativo recusado: perfil local incompativel.");
                throw new ForbiddenException("Perfil administrativo ativo necessario.");
            }
        }
    }
}
