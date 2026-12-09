package br.unitins.tp1.model;

import java.util.Locale;
import jakarta.ws.rs.BadRequestException;

/** Siglas oficiais dos 26 estados e do Distrito Federal. */
public enum UnidadeFederativa {
    AC, AL, AP, AM, BA, CE, DF, ES, GO, MA, MT, MS, MG, PA, PB, PR, PE, PI, RJ, RN, RS, RO, RR, SC, SP, SE, TO;

    public static UnidadeFederativa validar(String valor) {
        if (valor == null || valor.isBlank()) throw new BadRequestException("Informe a UF do endereco.");
        try { return valueOf(valor.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new BadRequestException("UF invalida."); }
    }
}
