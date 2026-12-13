package pl.infpol.ewidencja.serwis;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.infpol.ewidencja.model.Pracownik;
import pl.infpol.ewidencja.model.Przekazanie;
import pl.infpol.ewidencja.model.Sprzet;
import pl.infpol.ewidencja.model.StanSprzetu;
import pl.infpol.ewidencja.repozytorium.PracownikRepozytorium;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.repozytorium.SprzetRepozytorium;

import java.time.Clock;
import java.time.LocalDateTime;

/** Wydawanie i zwrot sprzętu. Tu są reguły, których nie wolno złamać. */
@Service
public class PrzekazanieSerwis {

    private final PrzekazanieRepozytorium przekazania;
    private final SprzetRepozytorium sprzety;
    private final PracownikRepozytorium pracownicy;
    private final Clock zegar;

    public PrzekazanieSerwis(PrzekazanieRepozytorium przekazania, SprzetRepozytorium sprzety,
                             PracownikRepozytorium pracownicy, Clock zegar) {
        this.przekazania = przekazania;
        this.sprzety = sprzety;
        this.pracownicy = pracownicy;
        this.zegar = zegar;
    }

    @Transactional
    public Przekazanie wydaj(Long sprzetId, Long pracownikId) {
        if (sprzetId == null) {
            throw new BladOperacjiException("Wybierz urządzenie do wydania.");
        }
        if (pracownikId == null) {
            throw new BladOperacjiException("Wybierz pracownika.");
        }
        Sprzet sprzet = sprzety.findById(sprzetId)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono urządzenia."));
        Pracownik pracownik = pracownicy.findById(pracownikId)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono pracownika."));

        if (przekazania.existsBySprzetIdAndDataZwrotuIsNull(sprzetId)) {
            throw zajete(sprzet);
        }

        Przekazanie p = new Przekazanie();
        p.setSprzet(sprzet);
        p.setPracownik(pracownik);
        p.setDataWydania(LocalDateTime.now(zegar).withNano(0));
        try {
            // saveAndFlush, żeby indeks unikalny w bazie zadziałał od razu,
            // także gdy dwie osoby wydają to samo urządzenie w tej samej chwili
            return przekazania.saveAndFlush(p);
        } catch (DataIntegrityViolationException e) {
            throw zajete(sprzet);
        }
    }

    @Transactional
    public Przekazanie zwroc(Long przekazanieId, StanSprzetu stan, String uwagi) {
        Przekazanie p = przekazania.findById(przekazanieId)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono przekazania."));
        if (!p.isAktywne()) {
            throw new BladOperacjiException("To urządzenie nie jest wydane, więc nie można go zwrócić.");
        }
        if (stan == null) {
            throw new BladOperacjiException("Zaznacz stan urządzenia przy zwrocie.");
        }
        if (uwagi != null && uwagi.length() > 500) {
            throw new BladOperacjiException("Uwagi mogą mieć najwyżej 500 znaków.");
        }
        p.setDataZwrotu(LocalDateTime.now(zegar).withNano(0));
        p.setStanPrzyZwrocie(stan);
        p.setUwagi(uwagi);
        return p;
    }

    private BladOperacjiException zajete(Sprzet s) {
        return new BladOperacjiException("Urządzenie " + s.getNumerInwentarzowy()
                + " jest już wydane innemu pracownikowi. Najpierw zarejestruj jego zwrot.");
    }
}
