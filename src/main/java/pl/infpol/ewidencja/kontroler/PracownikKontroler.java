package pl.infpol.ewidencja.kontroler;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.infpol.ewidencja.model.Pracownik;
import pl.infpol.ewidencja.repozytorium.DzialRepozytorium;
import pl.infpol.ewidencja.repozytorium.PracownikRepozytorium;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.serwis.BladOperacjiException;

@Controller
@RequestMapping("/pracownicy")
public class PracownikKontroler {

    private final PracownikRepozytorium pracownicy;
    private final DzialRepozytorium dzialy;
    private final PrzekazanieRepozytorium przekazania;

    public PracownikKontroler(PracownikRepozytorium pracownicy, DzialRepozytorium dzialy,
                              PrzekazanieRepozytorium przekazania) {
        this.pracownicy = pracownicy;
        this.dzialy = dzialy;
        this.przekazania = przekazania;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("pracownicy", q == null || q.isBlank()
                ? pracownicy.wszyscyPosortowani()
                : pracownicy.szukaj("%" + q.trim().toLowerCase() + "%"));
        model.addAttribute("q", q);
        return "pracownicy/lista";
    }

    @GetMapping("/{id}")
    public String szczegoly(@PathVariable Long id, Model model) {
        model.addAttribute("pracownik", pracownicy.findById(id)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono pracownika.")));
        model.addAttribute("historia", przekazania.historiaPracownika(id));
        return "pracownicy/szczegoly";
    }

    @GetMapping("/nowy")
    public String nowy(Model model) {
        model.addAttribute("pracownik", new Pracownik());
        model.addAttribute("dzialy", dzialy.findAllByOrderByNazwaAsc());
        return "pracownicy/formularz";
    }

    @GetMapping("/{id}/edycja")
    public String edycja(@PathVariable Long id, Model model) {
        model.addAttribute("pracownik", pracownicy.findById(id)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono pracownika.")));
        model.addAttribute("dzialy", dzialy.findAllByOrderByNazwaAsc());
        return "pracownicy/formularz";
    }

    @PostMapping("/zapisz")
    public String zapisz(@Valid @ModelAttribute("pracownik") Pracownik pracownik, BindingResult wynik,
                         Model model, RedirectAttributes przekierowanie) {
        if (pracownik.getEmail() != null) {
            boolean zajety = pracownik.getId() == null
                    ? pracownicy.existsByEmailIgnoreCase(pracownik.getEmail())
                    : pracownicy.existsByEmailIgnoreCaseAndIdNot(pracownik.getEmail(), pracownik.getId());
            if (zajety) {
                wynik.rejectValue("email", "unikalny", "Ten adres e-mail jest już przypisany innemu pracownikowi");
            }
        }
        if (wynik.hasErrors()) {
            model.addAttribute("dzialy", dzialy.findAllByOrderByNazwaAsc());
            return "pracownicy/formularz";
        }
        boolean nowy = pracownik.getId() == null;
        Pracownik zapisany = pracownicy.save(pracownik);
        przekierowanie.addFlashAttribute("sukces", (nowy ? "Dodano pracownika " : "Zapisano dane pracownika ")
                + zapisany.getImieINazwisko() + ".");
        return "redirect:/pracownicy/" + zapisany.getId();
    }
}
