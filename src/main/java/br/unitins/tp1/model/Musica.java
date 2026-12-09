package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Musica extends DefaultEntity {

    @Column(nullable = false, length = 100)
    private String titulo;

    private Integer faixa;

    // duracao em segundos
    private Integer duracao;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "id_vinil", nullable = false)
    private Vinil vinil;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Integer getFaixa() { return faixa; }
    public void setFaixa(Integer faixa) { this.faixa = faixa; }
    public Integer getDuracao() { return duracao; }
    public void setDuracao(Integer duracao) { this.duracao = duracao; }
    public Vinil getVinil() { return vinil; }
    public void setVinil(Vinil vinil) { this.vinil = vinil; }
}
