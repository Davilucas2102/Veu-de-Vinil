package br.unitins.tp1.repository;

import java.util.List;
import br.unitins.tp1.model.StatusVinil;
import br.unitins.tp1.model.CorDisco;
import br.unitins.tp1.model.Vinil;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VinilRepository implements PanacheRepository<Vinil> {

    // Bloqueia a linha da tabela base antes da leitura polimorfica (heranca JOINED).
    // Deve ser chamado dentro de uma transacao; o bloqueio dura ate commit/rollback.
    public Vinil findByIdParaCompra(Long id) {
        if (getEntityManager().createNativeQuery("SELECT id FROM vinil WHERE id = ?1 FOR UPDATE")
                .setParameter(1, id).getResultList().isEmpty()) {
            return null;
        }
        return findById(id);
    }

    public boolean possuiVersoes(Long id) {
        return getEntityManager().createQuery(
                "select count(v) from VersaoEspecialVinil v where v.vinilBase.id = :id", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }

    public List<Vinil> findByTitulo(String titulo) {
        return find("upper(titulo) LIKE upper(?1)", "%" + titulo + "%").list();
    }

    public List<Vinil> findByCantor(Long idCantor) {
        return find("select v from Vinil v join v.cantores c where c.id = ?1", idCantor).list();
    }

    public List<Vinil> findByEstiloMusical(Long idEstiloMusical) {
        return find("estiloMusical.id = ?1", idEstiloMusical).list();
    }

    public Vinil findByCodigoBarras(String codigoBarras) {
        return find("codigoBarras = ?1", codigoBarras).firstResult();
    }

    public List<Vinil> findDisponiveis() {
        return find("status = ?1 AND estoque > 0", StatusVinil.DISPONIVEL).list();
    }

    public Vinil findDisponivelById(Long id) {
        return find("id = ?1 AND status = ?2 AND estoque > 0", id, StatusVinil.DISPONIVEL).firstResult();
    }

    public List<Vinil> findDisponiveisByTitulo(String titulo) {
        return find("status = ?1 AND estoque > 0 AND upper(titulo) LIKE upper(?2)",
                StatusVinil.DISPONIVEL, "%" + titulo + "%").list();
    }
    public List<Vinil> findDisponiveisByCor(CorDisco cor) {
        return find("status = ?1 AND estoque > 0 AND informacaoFisica.corDisco = ?2 ORDER BY titulo, id",
                StatusVinil.DISPONIVEL, cor).list();
    }

    public List<Vinil> findDisponiveisByArtista(String nome) {
        return find("select distinct v from Vinil v join v.cantores c "
                + "where v.status = ?1 and v.estoque > 0 and upper(c.nome) = upper(?2) "
                + "order by v.titulo, v.id", StatusVinil.DISPONIVEL, nome).list();
    }

    public List<Vinil> findDisponiveisByGenero(String nome) {
        return find("status = ?1 AND estoque > 0 AND upper(estiloMusical.nome) = upper(?2) ORDER BY titulo, id",
                StatusVinil.DISPONIVEL, nome).list();
    }

    public List<String> findArtistasDisponiveis() {
        return getEntityManager().createQuery("select distinct c.nome from Vinil v join v.cantores c "
                + "where v.status = :status and v.estoque > 0 order by c.nome", String.class)
                .setParameter("status", StatusVinil.DISPONIVEL).getResultList();
    }

    public List<String> findGenerosDisponiveis() {
        return getEntityManager().createQuery("select distinct e.nome from Vinil v join v.estiloMusical e "
                + "where v.status = :status and v.estoque > 0 order by e.nome", String.class)
                .setParameter("status", StatusVinil.DISPONIVEL).getResultList();
    }
}
