package com.arbolgenealogico.model;

public enum TipoVinculo {
    PAREJA("Pareja"), HERMANOS("Hermanos"), TIO_SOBRINO("Tío/sobrino"), PRIMOS("Primos"), PADRINO_AHIJADO("Padrino/ahijado"), AMISTAD_FAMILIAR("Amistad familiar");
    private final String label;
    TipoVinculo(String label) { this.label = label; }
    public String getEtiqueta() { return label; }
    @Override public String toString() { return label; }
}
