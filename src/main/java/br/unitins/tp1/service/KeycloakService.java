package br.unitins.tp1.service;

import br.unitins.tp1.model.Perfil;

public interface KeycloakService {

    record KeycloakToken(String accessToken, String refreshToken, String tokenType, Long expiresIn) {}

    KeycloakToken autenticar(String email, String senha);

    KeycloakToken renovarToken(String refreshToken);

    String criarUsuario(String nome, String email, String senha, Perfil perfil);

    void atualizarUsuario(String keycloakId, String nome, String email, Boolean ativo);

    void atualizarPerfil(String keycloakId, Perfil perfil);

    void atualizarSenha(String keycloakId, String novaSenha);

    void excluirUsuario(String keycloakId);

    String buscarIdPorEmail(String email);
}
