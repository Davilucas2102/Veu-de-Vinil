package br.unitins.tp1.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public class DefaultEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;
    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;
    @Version
    @Column(name = "version", nullable = false, columnDefinition = "bigint default 0")
    private long version;

    @PrePersist
    public void gerarDataCriacao() { dataCriacao = LocalDateTime.now(); }
    @PreUpdate
    public void gerarDataAtualizacao() { dataAtualizacao = LocalDateTime.now(); }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public long getVersion() { return version; }
    // Apenas compara a versao recebida; o Hibernate controla o incremento.
    public void verificarVersion(Long esperada) {
        if (esperada != null && esperada.longValue() != version) {
            throw new br.unitins.tp1.exception.ConflictException("Registro alterado por outra operacao. Consulte os dados novamente.");
        }
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    @Override public int hashCode() { return id == null ? 0 : id.hashCode(); }
    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DefaultEntity other = (DefaultEntity) obj;
        return id != null && id.equals(other.id);
    }
}
