package pl.infpol.ewidencja.kontroler;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.infpol.ewidencja.model.Kategoria;
import pl.infpol.ewidencja.model.Sprzet;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.repozytorium.SprzetRepozytorium;
import pl.infpol.ewidencja.serwis.BladOperacjiException;
import pl.infpol.ewidencja.serwis.SprzetSerwis;

@Controller
@RequestMapping("/sprzet")
public class SprzetKontroler {

    private final SprzetRepozytorium sprzety;
    private final PrzekazanieRepozytorium przekazania;
    private final SprzetSerwis serwis;

    public SprzetKontroler(SprzetRepozytorium sprzety, PrzekazanieRepozytorium przekazania, SprzetSerwis serwis) {
        this.sprzety = sprzety;
        this.przekazania = przekazania;
        this.serwis = serwis;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String q,
                        @RequestParam(required = false) Kategoria kategoria,
                        @RequestParam(required = false) String status,
                        Model model) {
        model.addAttribute("wiersze", serwis.lista(q, kategoria, status));
        model.addAttribute("q", q);
        model.addAttribute("wybranaKategoria", kategoria);
        model.addAttribute("status", status);
        return "sprzet/lista";
    }

    @GetMapping("/{id}")
    public String szczegoly(@PathVariable Long id, Model model) {
        Sprzet s = sprzety.findById(id).orElseThrow(() -> new BladOperacjiException("Nie znaleziono urządzenia."));
        var historia = przekazania.historiaSprzetu(id);
        model.addAttribute("sprzet", s);
        model.addAttribute("historia", historia);
        model.addAttribute("aktywne", historia.stream().filter(p -> p.isAktywne()).findFirst().orElse(null));
        return "sprzet/szczegoly";
    }

    @GetMapping("/nowy")
    public String nowy(Model model) {
        model.addAttribute("sprzet", new Sprzet());
        return "sprzet/formularz";
    }

    @GetMapping("/{id}/edycja")
    public String edycja(@PathVariable Long id, Model model) {
        model.addAttribute("sprzet", sprzety.findById(id)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono urządzenia.")));
        return "sprzet/formularz";
    }

    @PostMapping("/zapisz")
    public String zapisz(@Valid @ModelAttribute("sprzet") Sprzet sprzet, BindingResult wynik,
                         RedirectAttributes przekierowanie) {
        sprawdzUnikalnosc(sprzet, wynik);
        if (wynik.hasErrors()) {
            return "sprzet/formularz";
        }
        boolean nowy = sprzet.getId() == null;
        Sprzet zapisany = sprzety.save(sprzet);
        przekierowanie.addFlashAttribute("sukces", nowy
                ? "Dodano urządzenie " + zapisany.getNumerInwentarzowy() + "."
                : "Zapisano zmiany w urządzeniu " + zapisany.getNumerInwentarzowy() + ".");
        return "redirect:/sprzet/" + zapisany.getId();
    }

    private void sprawdzUnikalnosc(Sprzet s, BindingResult wynik) {
        if (s.getNumerInwentarzowy() != null && !s.getNumerInwentarzowy().isBlank()) {
            boolean zajety = s.getId() == null
                    ? sprzety.existsByNumerInwentarzowyIgnoreCase(s.getNumerInwentarzowy())
                    : sprzety.existsByNumerInwentarzowyIgnoreCaseAndIdNot(s.getNumerInwentarzowy(), s.getId());
            if (zajety) {
                wynik.rejectValue("numerInwentarzowy", "unikalny", "Ten numer inwentarzowy jest już w ewidencji");
            }
        }
        if (s.getNumerSeryjny() != null && !s.getNumerSeryjny().isBlank()) {
            boolean zajety = s.getId() == null
                    ? sprzety.existsByNumerSeryjnyIgnoreCase(s.getNumerSeryjny())
                    : sprzety.existsByNumerSeryjnyIgnoreCaseAndIdNot(s.getNumerSeryjny(), s.getId());
            if (zajety) {
                wynik.rejectValue("numerSeryjny", "unikalny", "Ten numer seryjny jest już w ewidencji");
            }
        }
    }
}
