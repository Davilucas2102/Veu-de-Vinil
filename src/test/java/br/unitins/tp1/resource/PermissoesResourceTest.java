package br.unitins.tp1.resource;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.HttpMethod;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PermissoesResourceTest {
    @Test void todosEndpointsDosSeteCrudsExigemAdmin() {
        for (Class<?> classe : List.of(VinilResource.class, VersaoEspecialVinilResource.class,
                CantorResource.class, EstiloMusicalResource.class, MusicaResource.class,
                UsuarioResource.class, ClienteResource.class)) {
            for (Method metodo : classe.getDeclaredMethods()) {
                if (Arrays.stream(metodo.getAnnotations()).noneMatch(a -> a.annotationType().isAnnotationPresent(HttpMethod.class))) continue;
                assertFalse(metodo.isAnnotationPresent(PermitAll.class), metodo.toString());
                assertFalse(classe.isAnnotationPresent(PermitAll.class), classe.getName());
                RolesAllowed roles = metodo.getAnnotation(RolesAllowed.class);
                if (roles == null) roles = classe.getAnnotation(RolesAllowed.class);
                assertNotNull(roles, metodo.toString());
                assertArrayEquals(new String[]{"ADMIN"}, roles.value(), metodo.toString());
            }
        }
    }

    @Test void vitrinePublicaEOperacoesPrivadasMantemPermissoes() throws Exception {
        assertTrue(EcommerceResource.class.isAnnotationPresent(PermitAll.class));
        for (Class<?> classe : List.of(EnderecoResource.class, ListaDesejosResource.class,
                MeuPerfilResource.class, AlteracaoSenhaResource.class, PedidoResource.class)) {
            assertArrayEquals(new String[]{"CLIENTE"}, classe.getAnnotation(RolesAllowed.class).value());
        }
        for (Method metodo : CadastroEcommerceResource.class.getDeclaredMethods()) {
            if (metodo.getName().equals("complementar")) {
                assertArrayEquals(new String[]{"CLIENTE"}, metodo.getAnnotation(RolesAllowed.class).value());
            } else if (metodo.getName().equals("simples") || metodo.getName().equals("completo")) {
                assertTrue(metodo.isAnnotationPresent(PermitAll.class));
            }
        }
    }
}
