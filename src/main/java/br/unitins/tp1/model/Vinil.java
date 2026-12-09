package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Vinil extends DefaultEntity {

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(name = "ano_lancamento")
    private Integer anoLancamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(length = 500)
    private String descricao;

    @Column(name = "codigo_barras", unique = true, length = 14)
    private String codigoBarras;

    @Column(nullable = false)
    private Integer estoque = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusVinil status;

    // Vinil 0..* -- 1 EstiloMusical
    @ManyToOne
    @JoinColumn(name = "id_estilo_musical", nullable = false)
    private EstiloMusical estiloMusical;

    // Vinil 0..* -- 1 Usuario (quem cadastrou)
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Vinil 0..* -- 0..* Cantor
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "vinil_cantor",
            joinColumns = @JoinColumn(name = "id_vinil"),
            inverseJoinColumns = @JoinColumn(name = "id_cantor"))
    private List<Cantor> cantores = new ArrayList<>();

    // Vinil 1 *-- 0..* Musica (composicao)
    @OneToMany(mappedBy = "vinil", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Musica> musicas = new ArrayList<>();

    // Vinil 1 *-- 1 InformacaoFisicaVinil (composicao)
    @Embedded
    private InformacaoFisicaVinil informacaoFisica;

    // Identificador estável do grupo. Edições antigas sem vínculo continuam acessíveis.
    public Long getIdVinilBase() {
        if (this instanceof VersaoEspecialVinil especial && especial.getVinilBase() != null) {
            return especial.getVinilBase().getId();
        }
        return getId();
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getAnoLancamento() { return anoLancamento; }
    public void setAnoLancamento(Integer anoLancamento) { this.anoLancamento = anoLancamento; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public StatusVinil getStatus() { return status; }
    public void setStatus(StatusVinil status) { this.status = status; }
    public Integer getEstoque() { return estoque; }
    public void setEstoque(Integer estoque) { this.estoque = estoque; }
    public EstiloMusical getEstiloMusical() { return estiloMusical; }
    public void setEstiloMusical(EstiloMusical estiloMusical) { this.estiloMusical = estiloMusical; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public List<Cantor> getCantores() { return cantores; }
    public void setCantores(List<Cantor> cantores) { this.cantores = cantores; }
    public List<Musica> getMusicas() { return musicas; }
    public void setMusicas(List<Musica> musicas) { this.musicas = musicas; }
    public InformacaoFisicaVinil getInformacaoFisica() { return informacaoFisica; }
    public void setInformacaoFisica(InformacaoFisicaVinil informacaoFisica) { this.informacaoFisica = informacaoFisica; }
    public void adicionarMusica(Musica musica) { musicas.add(musica); musica.setVinil(this); }
}
