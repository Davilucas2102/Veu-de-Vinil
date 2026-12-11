package br.unitins.tp1.service;

import org.jboss.logging.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Perfil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class KeycloakServiceImpl implements KeycloakService {
    private static final Logger LOG = Logger.getLogger(KeycloakServiceImpl.class);

    @ConfigProperty(name = "keycloak.server-url", defaultValue = "http://localhost:8180")
    String serverUrl;

    @ConfigProperty(name = "keycloak.realm", defaultValue = "veu-de-vinil")
    String realm;

    @ConfigProperty(name = "keycloak.client-id", defaultValue = "veu-de-vinil-api")
    String clientId;

    @ConfigProperty(name = "keycloak.client-secret", defaultValue = "veu-de-vinil-secret")
    String clientSecret;

    @Inject
    ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    @Override
    public KeycloakToken autenticar(String email, String senha) {
        LOG.debug("KeycloakServiceImpl.autenticar: processando operacao");
        String form = formUrlEncoded(Map.of(
                "grant_type", "password",
                "client_id", clientId,
                "client_secret", clientSecret,
                "username", email,
                "password", senha,
                "scope", "openid profile email"
        ));

        HttpResponse<String> resp = enviarForm(tokenUrl(), form);
        if (resp.statusCode() == 400 || resp.statusCode() == 401) {
            throw new WebApplicationException("Email ou senha invalidos.", Response.Status.UNAUTHORIZED);
        }
        if (resp.statusCode() >= 400) {
            throw new ServiceUnavailableException("Erro ao autenticar no Keycloak: HTTP " + resp.statusCode());
        }
        return parseToken(resp.body());
    }

    @Override
    public KeycloakToken renovarToken(String refreshToken) {
        LOG.debug("KeycloakServiceImpl.renovarToken: processando operacao");
        String form = formUrlEncoded(Map.of(
                "grant_type", "refresh_token",
                "client_id", clientId,
                "client_secret", clientSecret,
                "refresh_token", refreshToken
        ));

        HttpResponse<String> resp = enviarForm(tokenUrl(), form);
        if (resp.statusCode() == 400 || resp.statusCode() == 401) {
            throw new WebApplicationException("Refresh token invalido ou expirado.", Response.Status.UNAUTHORIZED);
        }
        if (resp.statusCode() >= 400) {
            throw new ServiceUnavailableException("Erro ao renovar token no Keycloak: HTTP " + resp.statusCode());
        }
        return parseToken(resp.body());
    }

    @Override
    public String criarUsuario(String nome, String email, String senha, Perfil perfil) {
        LOG.debug("KeycloakServiceImpl.criarUsuario: processando operacao");
        String adminToken = obterServiceAccountToken();
        String[] partesNome = separarNome(nome);

        Map<String, Object> payload = Map.of(
                "username", email,
                "email", email,
                "emailVerified", false,
                "enabled", true,
                "firstName", partesNome[0],
                "lastName", partesNome[1],
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", senha,
                        "temporary", false
                ))
        );

        HttpResponse<String> resp = enviarJson("POST", adminUsersUrl(), payload, adminToken);
        if (resp.statusCode() == 409) {
            throw new ConflictException("Usuario ja cadastrado no Keycloak com este email.");
        }
        if (resp.statusCode() != 201) {
            throw new ServiceUnavailableException("Nao foi possivel criar usuario no Keycloak: HTTP " + resp.statusCode());
        }

        String location = resp.headers().firstValue("Location").orElse("");
        String keycloakId = location.contains("/") ? location.substring(location.lastIndexOf('/') + 1) : buscarIdPorEmail(email);
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new ServiceUnavailableException("Keycloak nao retornou o identificador da conta criada.");
        }
        try {
            atribuirRole(keycloakId, perfil.name(), adminToken);
        } catch (RuntimeException e) {
            try { excluirUsuario(keycloakId); }
            catch (RuntimeException cleanup) { e.addSuppressed(cleanup); }
            throw e;
        }
        return keycloakId;
    }

    @Override
    public void atualizarUsuario(String keycloakId, String nome, String email, Boolean ativo) {
        LOG.debug("KeycloakServiceImpl.atualizarUsuario: processando operacao");
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new ServiceUnavailableException("Usuario sem vinculo com Keycloak.");
        }
        String adminToken = obterServiceAccountToken();
        String[] partesNome = separarNome(nome);
        Map<String, Object> payload = Map.of(
                "username", email,
                "email", email,
                "firstName", partesNome[0],
                "lastName", partesNome[1],
                "enabled", ativo != null ? ativo : Boolean.TRUE
        );

        HttpResponse<String> resp = enviarJson("PUT", adminUsersUrl() + "/" + keycloakId, payload, adminToken);
        if (resp.statusCode() == 409) {
            throw new ConflictException("Email ja em uso no Keycloak.");
        }
        if (resp.statusCode() >= 400) {
            throw new ServiceUnavailableException("Erro ao atualizar usuario no Keycloak: HTTP " + resp.statusCode());
        }
    }

    @Override
    public void atualizarSenha(String keycloakId, String novaSenha) {
        LOG.debug("KeycloakServiceImpl.atualizarSenha: processando operacao");
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new ServiceUnavailableException("Usuario sem vinculo com Keycloak.");
        }
        String adminToken = obterServiceAccountToken();
        Map<String, Object> payload = Map.of(
                "type", "password",
                "value", novaSenha,
                "temporary", false
        );

        HttpResponse<String> resp = enviarJson("PUT", adminUsersUrl() + "/" + keycloakId + "/reset-password", payload, adminToken);
        if (resp.statusCode() >= 400) {
            throw new ServiceUnavailableException("Erro ao atualizar senha no Keycloak: HTTP " + resp.statusCode());
        }
    }

    @Override
    public void excluirUsuario(String keycloakId) {
        LOG.debug("KeycloakServiceImpl.excluirUsuario: processando operacao");
        if (keycloakId == null || keycloakId.isBlank()) {
            return;
        }
        String adminToken = obterServiceAccountToken();
        HttpRequest req = HttpRequest.newBuilder().timeout(Duration.ofSeconds(60))
                .uri(URI.create(adminUsersUrl() + "/" + keycloakId))
                .header("Authorization", "Bearer " + adminToken)
                .DELETE()
                .build();
        HttpResponse<String> resp = executar(req);
        if (resp.statusCode() != 204 && resp.statusCode() != 404) {
            throw new ServiceUnavailableException("Erro ao excluir usuario no Keycloak: HTTP " + resp.statusCode());
        }
    }

    @Override
    public String buscarIdPorEmail(String email) {
        String adminToken = obterServiceAccountToken();
        String url = adminUsersUrl() + "?email=" + URLEncoder.encode(email, StandardCharsets.UTF_8) + "&exact=true";
        HttpRequest req = HttpRequest.newBuilder().timeout(Duration.ofSeconds(60))
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + adminToken)
                .GET()
                .build();
        HttpResponse<String> resp = executar(req);
        if (resp.statusCode() != 200) {
            throw new ServiceUnavailableException("Falha ao consultar usuario no Keycloak.");
        }
        try {
            JsonNode array = objectMapper.readTree(resp.body());
            if (array.isArray() && !array.isEmpty()) {
                return array.get(0).path("id").asText(null);
            }
            return null;
        } catch (IOException e) {
            throw new ServiceUnavailableException("Resposta invalida do Keycloak.");
        }
    }

    @Override
    public void atualizarPerfil(String keycloakId, Perfil perfil) {
        LOG.debug("KeycloakServiceImpl.atualizarPerfil: processando operacao");
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new ServiceUnavailableException("Usuario sem vinculo com Keycloak.");
        }
        String token = obterServiceAccountToken();
        String url = adminUsersUrl() + "/" + keycloakId + "/role-mappings/realm";
        HttpResponse<String> resp = executar(HttpRequest.newBuilder().timeout(Duration.ofSeconds(60))
                .uri(URI.create(url)).header("Authorization", "Bearer " + token).GET().build());
        if (resp.statusCode() != 200) throw new ServiceUnavailableException("Falha ao consultar perfis.");
        try {
            JsonNode roles = objectMapper.readTree(resp.body());
            if (!roles.isArray()) throw new ServiceUnavailableException("Resposta invalida de perfis.");
            boolean possuiPerfil = false;
            for (JsonNode role : roles) {
                String nome = role.path("name").asText();
                if (perfil.name().equals(nome)) possuiPerfil = true;
                else if ("ADMIN".equals(nome) || "CLIENTE".equals(nome)) {
                    if (enviarJson("DELETE", url, List.of(role), token).statusCode() != 204) {
                        throw new ServiceUnavailableException("Falha ao remover perfil antigo.");
                    }
                }
            }
            if (!possuiPerfil) atribuirRole(keycloakId, perfil.name(), token);
        } catch (IOException e) {
            throw new ServiceUnavailableException("Resposta invalida de perfis.");
        }
    }

    private void atribuirRole(String keycloakId, String roleName, String adminToken) {
        String roleUrl = serverUrl + "/admin/realms/" + realm + "/roles/" + roleName;
        HttpRequest getRole = HttpRequest.newBuilder().timeout(Duration.ofSeconds(60))
                .uri(URI.create(roleUrl))
                .header("Authorization", "Bearer " + adminToken)
                .GET()
                .build();
        HttpResponse<String> roleResp = executar(getRole);
        if (roleResp.statusCode() != 200) {
            throw new ServiceUnavailableException("Nao foi possivel consultar o perfil no Keycloak.");
        }
        try {
            JsonNode roleNode = objectMapper.readTree(roleResp.body());
            String mappingUrl = adminUsersUrl() + "/" + keycloakId + "/role-mappings/realm";
            HttpResponse<String> mappingResp = enviarJson("POST", mappingUrl, List.of(roleNode), adminToken);
            if (mappingResp.statusCode() != 204) {
                throw new ServiceUnavailableException("Nao foi possivel atribuir o perfil no Keycloak.");
            }
        } catch (IOException e) {
            throw new ServiceUnavailableException("Erro ao mapear role no Keycloak.");
        }
    }

    private String obterServiceAccountToken() {
        String form = formUrlEncoded(Map.of(
                "grant_type", "client_credentials",
                "client_id", clientId,
                "client_secret", clientSecret
        ));
        HttpResponse<String> resp = enviarForm(tokenUrl(), form);
        if (resp.statusCode() >= 400) {
            throw new ServiceUnavailableException("Nao foi possivel obter token administrativo do Keycloak.");
        }
        return parseToken(resp.body()).accessToken();
    }

    private String tokenUrl() {
        return serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";
    }

    private String adminUsersUrl() {
        return serverUrl + "/admin/realms/" + realm + "/users";
    }

    private KeycloakToken parseToken(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            return new KeycloakToken(
                    node.path("access_token").asText(),
                    node.path("refresh_token").asText(null),
                    node.path("token_type").asText("Bearer"),
                    node.path("expires_in").asLong(0)
            );
        } catch (IOException e) {
            throw new ServiceUnavailableException("Resposta invalida recebida do Keycloak.");
        }
    }

    private HttpResponse<String> enviarForm(String url, String body) {
        HttpRequest req = HttpRequest.newBuilder().timeout(Duration.ofSeconds(60))
                .uri(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return executar(req);
    }

    private HttpResponse<String> enviarJson(String method, String url, Object payload, String bearerToken) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            HttpRequest.Builder builder = HttpRequest.newBuilder().timeout(Duration.ofSeconds(60))
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + bearerToken);

            HttpRequest req = builder.method(method, HttpRequest.BodyPublishers.ofString(json)).build();
            return executar(req);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao serializar payload para o Keycloak.", e);
        }
    }

    private HttpResponse<String> executar(HttpRequest req) {
        long inicio = System.nanoTime();

        try {
            HttpResponse<String> resposta =
                httpClient.send(req, HttpResponse.BodyHandlers.ofString());

            long tempo = (System.nanoTime() - inicio) / 1000000;

            LOG.debugf("Keycloak: %s -> HTTP %d em %d ms",
                req.method(), resposta.statusCode(), tempo);

            if (resposta.statusCode() >= 500) {
                LOG.warnf("Keycloak retornou HTTP %d",
                    resposta.statusCode());
            }

            return resposta;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.warn("Comunicacao com o Keycloak interrompida.");
            throw new ServiceUnavailableException(
                "Comunicacao com o Keycloak interrompida.");

        } catch (IOException e) {
            LOG.warnf("Falha de comunicacao com Keycloak: %s",
                e.getClass().getSimpleName());

            throw new ServiceUnavailableException(
                "Keycloak indisponivel no momento.");
        }
    }

    private String formUrlEncoded(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        params.forEach((k, v) -> {
            if (!sb.isEmpty()) {
                sb.append('&');
            }
            sb.append(URLEncoder.encode(k, StandardCharsets.UTF_8))
              .append('=')
              .append(URLEncoder.encode(v, StandardCharsets.UTF_8));
        });
        return sb.toString();
    }

    private String[] separarNome(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            return new String[] {"Usuario", "VeuDeVinil"};
        }
        String trimmed = nomeCompleto.trim();
        int espaco = trimmed.indexOf(' ');
        if (espaco < 0) {
            return new String[] {trimmed, trimmed};
        }
        return new String[] {trimmed.substring(0, espaco), trimmed.substring(espaco + 1).trim()};
    }
}
