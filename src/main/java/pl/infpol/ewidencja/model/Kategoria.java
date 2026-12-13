package pl.infpol.ewidencja.model;

public enum Kategoria {
    LAPTOP("Laptop"),
    MONITOR("Monitor"),
    AKCESORIUM("Akcesorium"),
    INNE("Inne");

    private final String etykieta;

    Kategoria(String etykieta) {
        this.etykieta = etykieta;
    }

    public String getEtykieta() {
        return etykieta;
    }
}
