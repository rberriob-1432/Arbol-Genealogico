package com.arbolgenealogico.model;

public record Vinculo(String idIntegrante, TipoVinculo type) {
    public Vinculo {
        if (idIntegrante == null || idIntegrante.isBlank() || type == null) throw new IllegalArgumentException("Relación inválida.");
    }
}
