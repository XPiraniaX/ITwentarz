package pl.infpol.ewidencja.serwis;

import pl.infpol.ewidencja.model.Przekazanie;
import pl.infpol.ewidencja.model.Sprzet;

/** Urządzenie razem z aktualnym przekazaniem (null, gdy urządzenie jest wolne). */
public record WierszSprzetu(Sprzet sprzet, Przekazanie aktywne) {

    public boolean isWolne() {
        return aktywne == null;
    }
}
