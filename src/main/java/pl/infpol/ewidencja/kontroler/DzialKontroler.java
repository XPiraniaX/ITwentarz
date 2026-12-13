package pl.infpol.ewidencja.kontroler;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.infpol.ewidencja.model.Dzial;
import pl.infpol.ewidencja.repozytorium.DzialRepozytorium;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/dzialy")
public class DzialKontroler {

    private final DzialRepozytorium dzialy;

    public DzialKontroler(DzialRepozytorium dzialy) {
        this.dzialy = dzialy;
    }

    @GetMapping
    public String lista(Model model) {
        Map<Long, Long> liczby = new HashMap<>();
        for (Object[] w : dzialy.liczbaPracownikowWDzialach()) {
            liczby.put((Long) w[0], (Long) w[1]);
        }
        model.addAttribute("dzialy", dzialy.findAllByOrderByNazwaAsc());
        model.addAttribute("liczby", liczby);
        return "dzialy/lista";
    }

    @PostMapping("/zapisz")
    public String zapisz(@RequestParam(required = false) Long id, @RequestParam String nazwa,
                         RedirectAttributes przekierowanie) {
        String n = nazwa == null ? "" : nazwa.trim();
        if (n.isEmpty()) {
            przekierowanie.addFlashAttribute("blad", "Nazwa działu nie może być pusta.");
            return "redirect:/dzialy";
        }
        if (n.length() > 100) {
            przekierowanie.addFlashAttribute("blad", "Nazwa działu może mieć najwyżej 100 znaków.");
            return "redirect:/dzialy";
        }
        boolean zajeta = id == null ? dzialy.existsByNazwaIgnoreCase(n) : dzialy.existsByNazwaIgnoreCaseAndIdNot(n, id);
        if (zajeta) {
            przekierowanie.addFlashAttribute("blad", "Dział o nazwie „" + n + "” już istnieje.");
            return "redirect:/dzialy";
        }
        Dzial d = id == null ? new Dzial() : dzialy.findById(id).orElseThrow();
        d.setNazwa(n);
        dzialy.save(d);
        przekierowanie.addFlashAttribute("sukces", id == null ? "Dodano dział „" + n + "”." : "Zmieniono nazwę działu.");
        return "redirect:/dzialy";
    }
}
