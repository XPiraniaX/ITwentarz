package pl.infpol.ewidencja.kontroler;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pl.infpol.ewidencja.model.Kategoria;
import pl.infpol.ewidencja.model.StanSprzetu;

/** Dane potrzebne w wielu widokach (listy wyboru, aktywna pozycja menu). */
@ControllerAdvice
public class WspolneDaneWidoku {

    @ModelAttribute("kategorie")
    public Kategoria[] kategorie() {
        return Kategoria.values();
    }

    @ModelAttribute("stany")
    public StanSprzetu[] stany() {
        return StanSprzetu.values();
    }

    @ModelAttribute("sciezka")
    public String sciezka(HttpServletRequest req) {
        return req.getRequestURI();
    }
}
