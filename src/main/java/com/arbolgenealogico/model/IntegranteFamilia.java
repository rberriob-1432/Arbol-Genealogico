package com.arbolgenealogico.model;

import java.util.Objects;

public class IntegranteFamilia {
    private final String id;
    private String fullName;
    private int birthYear;

    public IntegranteFamilia(String id, String fullName, int birthYear) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("El identificador es obligatorio.");
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (birthYear < 0 || birthYear > 2100) throw new IllegalArgumentException("Año de nacimiento inválido.");
        this.id = id.trim().toUpperCase();
        this.fullName = fullName.trim();
        this.birthYear = birthYear;
    }
    public String getId() { return id; }
    public String getNombreCompleto() { return fullName; }
    public int getAnioNacimiento() { return birthYear; }
    public void actualizarDatos(String fullName, int birthYear) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (birthYear < 0 || birthYear > 2100) throw new IllegalArgumentException("Año de nacimiento inválido.");
        this.fullName = fullName.trim(); this.birthYear = birthYear;
    }
    @Override public boolean equals(Object o) { return o instanceof IntegranteFamilia m && id.equals(m.id); }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() { return id + " - " + fullName + " (" + birthYear + ")"; }
}
