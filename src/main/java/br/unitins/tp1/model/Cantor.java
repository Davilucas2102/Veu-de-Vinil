package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Cantor extends DefaultEntity {

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoArtista tipo;

    @Column(length = 60)
    private String pais;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public TipoArtista getTipo() { return tipo; }
    public void setTipo(TipoArtista tipo) { this.tipo = tipo; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
}
