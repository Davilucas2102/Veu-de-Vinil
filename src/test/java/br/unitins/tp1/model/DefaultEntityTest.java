package br.unitins.tp1.model;

import static org.junit.jupiter.api.Assertions.*;
import br.unitins.tp1.exception.ConflictException;
import org.junit.jupiter.api.Test;

class DefaultEntityTest {
    @Test void registraCriacaoEAtualizacao() {
        Vinil entidade = new Vinil();
        entidade.gerarDataCriacao();
        var criacao = entidade.getDataCriacao();
        assertNotNull(criacao);
        assertNull(entidade.getDataAtualizacao());
        entidade.gerarDataAtualizacao();
        assertNotNull(entidade.getDataAtualizacao());
        assertEquals(criacao, entidade.getDataCriacao());
        assertFalse(entidade.getDataAtualizacao().isBefore(criacao));
    }

    @Test void versaoAntigaOuIncorretaGeraConflito() {
        Vinil entidade = new Vinil();
        assertDoesNotThrow(() -> entidade.verificarVersion(0L));
        assertDoesNotThrow(() -> entidade.verificarVersion(null));
        assertThrows(ConflictException.class, () -> entidade.verificarVersion(1L));
    }
}
