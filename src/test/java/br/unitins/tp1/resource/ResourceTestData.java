package br.unitins.tp1.resource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import br.unitins.tp1.model.Cantor;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.EstiloMusical;
import br.unitins.tp1.model.InformacaoFisicaVinil;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.model.TipoArtista;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.VersaoEspecialVinil;
import br.unitins.tp1.model.Vinil;

/** Dados simples reutilizados pelos testes unitarios dos recursos. */
final class ResourceTestData {
    private ResourceTestData() {}

    static Cantor cantor() {
        Cantor cantor = new Cantor();
        cantor.setId(1L);
        cantor.setNome("Charli XCX");
        cantor.setTipo(TipoArtista.SOLO);
        cantor.setPais("Reino Unido");
        return cantor;
    }

    static Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setNome("Administrador");
        usuario.setEmail("admin@veudevinil.com");
        usuario.setSenha("hash-da-senha");
        usuario.setCargo("Administrador");
        usuario.setPerfil(Perfil.ADMIN);
        usuario.setAtivo(true);
        return usuario;
    }

    static Cliente cliente() {
        Usuario usuario = new Usuario();
        usuario.setId(6L);
        usuario.setNome("Davi Lucas");
        usuario.setEmail("davi@example.com");
        usuario.setSenha("hash-da-senha");
        usuario.setCargo("Cliente");
        usuario.setPerfil(Perfil.CLIENTE);
        usuario.setAtivo(true);

        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setUsuario(usuario);
        cliente.setCpf("11122233344");
        cliente.setTelefone("63999990000");
        cliente.setDataNascimento(LocalDate.of(2000, 1, 15));
        cliente.setCadastroCompleto(true);
        return cliente;
    }

    static EstiloMusical estilo() {
        EstiloMusical estilo = new EstiloMusical();
        estilo.setId(3L);
        estilo.setNome("Pop");
        estilo.setDescricao("Pop contemporâneo");
        return estilo;
    }

    static Vinil vinil() {
        Vinil vinil = new Vinil();
        preencherVinil(vinil);
        vinil.setId(4L);
        return vinil;
    }

    static VersaoEspecialVinil versaoEspecial() {
        VersaoEspecialVinil vinil = new VersaoEspecialVinil();
        preencherVinil(vinil);
        vinil.setId(5L);
        vinil.setTipoEdicao("Edição limitada");
        vinil.setItemExtra("Pôster");
        return vinil;
    }

    private static void preencherVinil(Vinil vinil) {
        vinil.setTitulo("Pop 2");
        vinil.setAnoLancamento(2017);
        vinil.setPreco(new BigDecimal("99.90"));
        vinil.setDescricao("Álbum de pop eletrônico");
        vinil.setCodigoBarras("1234567890123");
        vinil.setStatus(StatusVinil.DISPONIVEL);
        vinil.setEstoque(10);
        vinil.setEstiloMusical(estilo());
        vinil.setUsuario(usuario());
        vinil.setCantores(new ArrayList<>(java.util.List.of(cantor())));
        InformacaoFisicaVinil info = new InformacaoFisicaVinil();
        info.setAlbumDuplo(false);
        info.setCorDisco(CorDisco.PRETO);
        info.setPossuiEncarte(true);
        info.setPossuiPoster(false);
        info.setGramatura("180g");
        info.setTamanho("12 polegadas");
        vinil.setInformacaoFisica(info);
    }
}
