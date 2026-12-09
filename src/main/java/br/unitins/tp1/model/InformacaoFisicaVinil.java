package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * No UML esta classe nao possui id e esta ligada a Vinil por composicao (1 para 1),
 * entao e mapeada como @Embeddable: seus dados ficam na propria tabela "vinil".
 */
@Embeddable
public class InformacaoFisicaVinil {

    @Column(name = "album_duplo", nullable = false)
    private Boolean albumDuplo;

    @Enumerated(EnumType.STRING)
    @Column(name = "cor_disco", nullable = false, length = 20)
    private CorDisco corDisco;

    @Column(name = "possui_encarte", nullable = false)
    private Boolean possuiEncarte;

    @Column(name = "possui_poster", nullable = false)
    private Boolean possuiPoster;

    @Column(length = 30)
    private String gramatura;

    @Column(length = 30)
    private String tamanho;

    public Boolean getAlbumDuplo() { return albumDuplo; }
    public void setAlbumDuplo(Boolean albumDuplo) { this.albumDuplo = albumDuplo; }
    public CorDisco getCorDisco() { return corDisco; }
    public void setCorDisco(CorDisco corDisco) { this.corDisco = corDisco; }
    public Boolean getPossuiEncarte() { return possuiEncarte; }
    public void setPossuiEncarte(Boolean possuiEncarte) { this.possuiEncarte = possuiEncarte; }
    public Boolean getPossuiPoster() { return possuiPoster; }
    public void setPossuiPoster(Boolean possuiPoster) { this.possuiPoster = possuiPoster; }
    public String getGramatura() { return gramatura; }
    public void setGramatura(String gramatura) { this.gramatura = gramatura; }
    public String getTamanho() { return tamanho; }
    public void setTamanho(String tamanho) { this.tamanho = tamanho; }
}
