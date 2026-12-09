package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "versao_especial_vinil")
@PrimaryKeyJoinColumn(name = "id")
public class VersaoEspecialVinil extends Vinil {

    @Column(name = "tipo_edicao", nullable = false, length = 50)
    private String tipoEdicao;

    @Column(name = "item_extra", length = 200)
    private String itemExtra;

    // Vínculo explícito com o álbum original, sem compartilhar preço ou estoque.
    @ManyToOne
    @JoinColumn(name = "id_vinil_base")
    private Vinil vinilBase;

    public Vinil getVinilBase() { return vinilBase; }
    public void setVinilBase(Vinil vinilBase) { this.vinilBase = vinilBase; }

    public String getTipoEdicao() { return tipoEdicao; }
    public void setTipoEdicao(String tipoEdicao) { this.tipoEdicao = tipoEdicao; }
    public String getItemExtra() { return itemExtra; }
    public void setItemExtra(String itemExtra) { this.itemExtra = itemExtra; }
}
