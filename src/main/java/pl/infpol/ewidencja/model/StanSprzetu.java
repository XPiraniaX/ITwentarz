package pl.infpol.ewidencja.model;

/** Stan techniczny urządzenia zapisywany przy zwrocie. */
public enum StanSprzetu {
    SPRAWNE("Sprawne"),
    USZKODZONE("Uszkodzone"),
    DO_SERWISU("Do serwisu");

    private final String etykieta;

    StanSprzetu(String etykieta) {
        this.etykieta = etykieta;
    }

    public String getEtykieta() {
        return etykieta;
    }
}
