package pl.infpol.ewidencja.kontroler;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.infpol.ewidencja.repozytorium.PracownikRepozytorium;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.repozytorium.SprzetRepozytorium;

import java.time.LocalDate;

@Controller
public class StronaGlownaKontroler {

    private final SprzetRepozytorium sprzety;
    private final PrzekazanieRepozytorium przekazania;
    private final PracownikRepozytorium pracownicy;

    public StronaGlownaKontroler(SprzetRepozytorium sprzety, PrzekazanieRepozytorium przekazania,
                                 PracownikRepozytorium pracownicy) {
        this.sprzety = sprzety;
        this.przekazania = przekazania;
        this.pracownicy = pracownicy;
    }

    @GetMapping("/")
    public String start(Model model) {
        long wszystkie = sprzety.count();
        long wydane = przekazania.countByDataZwrotuIsNull();
        LocalDate dzis = LocalDate.now();
        model.addAttribute("wszystkie", wszystkie);
        model.addAttribute("wydane", wydane);
        model.addAttribute("wolne", wszystkie - wydane);
        model.addAttribute("pracownikow", pracownicy.count());
        model.addAttribute("gwarancjaKonczySie", sprzety.countByKoniecGwarancjiBetween(dzis, dzis.plusDays(60)));
        model.addAttribute("operacje", przekazania.ostatnieOperacje(PageRequest.of(0, 8)));
        return "start";
    }

    @GetMapping("/logowanie")
    public String logowanie() {
        return "logowanie";
    }
}
