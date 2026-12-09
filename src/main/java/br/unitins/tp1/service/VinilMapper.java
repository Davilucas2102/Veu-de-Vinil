package br.unitins.tp1.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import br.unitins.tp1.dto.InformacaoFisicaVinilDTO;
import br.unitins.tp1.dto.VinilBaseDTO;
import br.unitins.tp1.model.Cantor;
import br.unitins.tp1.model.InformacaoFisicaVinil;
import br.unitins.tp1.model.Vinil;
import br.unitins.tp1.repository.CantorRepository;
import br.unitins.tp1.repository.EstiloMusicalRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;

/**
 * Copia os dados de um DTO (Vinil ou VersaoEspecialVinil) para a entidade,
 * buscando estilo, usuario e cantores pelos ids recebidos.
 * Deve ser chamado dentro de uma transacao.
 */
@ApplicationScoped
public class VinilMapper {

    @Inject
    CantorRepository cantorRepository;

    @Inject
    EstiloMusicalRepository estiloRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    public void preencher(Vinil v, VinilBaseDTO dto) {
        if (dto.estoque() == null || dto.estoque() < 0 || dto.status() == null
                || (dto.status() == br.unitins.tp1.model.StatusVinil.DISPONIVEL && dto.estoque() == 0)
                || (dto.status() == br.unitins.tp1.model.StatusVinil.ESGOTADO && dto.estoque() > 0)) {
            throw new BadRequestException("Estoque e status do vinil inconsistentes.");
        }
        var estilo = estiloRepository.findById(dto.idEstiloMusical());
        if (estilo == null) {
            throw new BadRequestException("Estilo musical nao encontrado.");
        }
        var usuario = usuarioRepository.findById(dto.idUsuario());
        if (usuario == null) {
            throw new BadRequestException("Usuario nao encontrado.");
        }

        List<Cantor> cantores = new ArrayList<>();
        if (dto.idsCantores() != null) {
            // LinkedHashSet remove ids repetidos (evita linha duplicada na tabela vinil_cantor)
            for (Long idCantor : new LinkedHashSet<>(dto.idsCantores())) {
                Cantor c = cantorRepository.findById(idCantor);
                if (c == null) {
                    throw new BadRequestException("Cantor nao encontrado: " + idCantor);
                }
                cantores.add(c);
            }
        }

        v.setTitulo(dto.titulo());
        v.setAnoLancamento(dto.anoLancamento());
        v.setPreco(dto.preco());
        v.setDescricao(dto.descricao());
        v.setCodigoBarras(dto.codigoBarras());
        v.setStatus(dto.status());
        v.setEstoque(dto.estoque());
        v.setEstiloMusical(estilo);
        v.setUsuario(usuario);
        v.getCantores().clear();
        v.getCantores().addAll(cantores);
        v.setInformacaoFisica(toEntity(dto.informacaoFisica()));
    }

    private InformacaoFisicaVinil toEntity(InformacaoFisicaVinilDTO d) {
        InformacaoFisicaVinil i = new InformacaoFisicaVinil();
        i.setAlbumDuplo(d.albumDuplo());
        i.setCorDisco(d.corDisco());
        i.setPossuiEncarte(d.possuiEncarte());
        i.setPossuiPoster(d.possuiPoster());
        i.setGramatura(d.gramatura());
        i.setTamanho(d.tamanho());
        return i;
    }
}
