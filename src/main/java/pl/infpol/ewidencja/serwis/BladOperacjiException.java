package pl.infpol.ewidencja.serwis;

/** Błąd reguły biznesowej, którego komunikat pokazujemy użytkownikowi. */
public class BladOperacjiException extends RuntimeException {

    public BladOperacjiException(String komunikat) {
        super(komunikat);
    }
}
