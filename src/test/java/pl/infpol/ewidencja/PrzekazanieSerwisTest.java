package pl.infpol.ewidencja;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.infpol.ewidencja.model.Przekazanie;
import pl.infpol.ewidencja.model.Sprzet;
import pl.infpol.ewidencja.model.StanSprzetu;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.repozytorium.SprzetRepozytorium;
import pl.infpol.ewidencja.serwis.BladOperacjiException;
import pl.infpol.ewidencja.serwis.PrzekazanieSerwis;

import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;

/** Testy reguł z karty zlecenia: blokada podwójnego przypisania, zwrot, historia. */
@SpringBootTest
@ActiveProfiles("test")
class PrzekazanieSerwisTest {

    @Autowired PrzekazanieSerwis serwis;
    @Autowired SprzetRepozytorium sprzety;
    @Autowired PrzekazanieRepozytorium przekazania;
    @Autowired Flyway flyway;

    private Long wolneUrzadzenie;

    @BeforeEach
    void czystaBaza() {
        flyway.clean();
        flyway.migrate();
        wolneUrzadzenie = sprzety.wolne().get(0).getId();
    }

    @Test
    void wydanieWolnegoUrzadzeniaZapisujeAktywnePrzekazanie() {
        Przekazanie p = serwis.wydaj(wolneUrzadzenie, 1L);

        assertThat(p.getId()).isNotNull();
        assertThat(p.isAktywne()).isTrue();
        assertThat(przekazania.existsBySprzetIdAndDataZwrotuIsNull(wolneUrzadzenie)).isTrue();
    }

    @Test
    void nieMoznaWydacZajetegoUrzadzeniaDrugiejOsobie() {
        serwis.wydaj(wolneUrzadzenie, 1L);

        assertThatThrownBy(() -> serwis.wydaj(wolneUrzadzenie, 2L))
                .isInstanceOf(BladOperacjiException.class)
                .hasMessageContaining("jest już wydane");
        long aktywne = przekazania.historiaSprzetu(wolneUrzadzenie).stream().filter(Przekazanie::isAktywne).count();
        assertThat(aktywne).isEqualTo(1);
    }

    @Test
    void dwaJednoczesneWydaniaTegoSamegoUrzadzeniaKonczaSieJednymSukcesem() throws Exception {
        ExecutorService watki = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Boolean> proba1 = () -> { start.await(); return probuj(1L); };
        Callable<Boolean> proba2 = () -> { start.await(); return probuj(2L); };
        Future<Boolean> a = watki.submit(proba1);
        Future<Boolean> b = watki.submit(proba2);
        start.countDown();
        int sukcesy = (a.get() ? 1 : 0) + (b.get() ? 1 : 0);
        watki.shutdown();

        assertThat(sukcesy).isEqualTo(1);
    }

    private boolean probuj(Long pracownikId) {
        try {
            serwis.wydaj(wolneUrzadzenie, pracownikId);
            return true;
        } catch (BladOperacjiException e) {
            return false;
        }
    }

    @Test
    void zwrotUwalniaUrzadzenieIZapisujeStan() {
        Przekazanie p = serwis.wydaj(wolneUrzadzenie, 1L);

        serwis.zwroc(p.getId(), StanSprzetu.USZKODZONE, "Rysy na obudowie");

        Przekazanie poZwrocie = przekazania.findById(p.getId()).orElseThrow();
        assertThat(poZwrocie.getDataZwrotu()).isNotNull();
        assertThat(poZwrocie.getStanPrzyZwrocie()).isEqualTo(StanSprzetu.USZKODZONE);
        assertThat(poZwrocie.getUwagi()).isEqualTo("Rysy na obudowie");
        assertThat(sprzety.wolne()).extracting(Sprzet::getId).contains(wolneUrzadzenie);
    }

    @Test
    void nieMoznaZwrocicUrzadzeniaKtoreNieJestWydane() {
        Przekazanie p = serwis.wydaj(wolneUrzadzenie, 1L);
        serwis.zwroc(p.getId(), StanSprzetu.SPRAWNE, null);

        assertThatThrownBy(() -> serwis.zwroc(p.getId(), StanSprzetu.SPRAWNE, null))
                .isInstanceOf(BladOperacjiException.class)
                .hasMessageContaining("nie jest wydane");
    }

    @Test
    void zwrotWymagaStanuUrzadzenia() {
        Przekazanie p = serwis.wydaj(wolneUrzadzenie, 1L);

        assertThatThrownBy(() -> serwis.zwroc(p.getId(), null, null))
                .isInstanceOf(BladOperacjiException.class)
                .hasMessageContaining("stan");
    }

    @Test
    void poZwrocieMoznaWydacUrzadzenieKolejnejOsobieAHistoriaMaObaWpisy() {
        Przekazanie pierwsze = serwis.wydaj(wolneUrzadzenie, 1L);
        serwis.zwroc(pierwsze.getId(), StanSprzetu.SPRAWNE, null);
        int przed = przekazania.historiaSprzetu(wolneUrzadzenie).size();

        serwis.wydaj(wolneUrzadzenie, 2L);

        assertThat(przekazania.historiaSprzetu(wolneUrzadzenie)).hasSize(przed + 1);
    }

    @Test
    void wyszukanieHistoriiUrzadzeniaTrwaKrocejNiz500ms() {
        przekazania.historiaSprzetu(1L); // rozgrzanie połączenia i zapytania
        long najdluzej = 0;
        for (long id = 1; id <= 70; id++) {
            long t0 = System.nanoTime();
            przekazania.historiaSprzetu(id);
            najdluzej = Math.max(najdluzej, (System.nanoTime() - t0) / 1_000_000);
        }
        System.out.println("Najdłuższe wyszukanie historii: " + najdluzej + " ms");
        assertThat(najdluzej).isLessThan(500);
    }
}
