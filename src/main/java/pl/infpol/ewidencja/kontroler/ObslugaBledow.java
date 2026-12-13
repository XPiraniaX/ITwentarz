package pl.infpol.ewidencja.kontroler;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pl.infpol.ewidencja.serwis.BladOperacjiException;

@ControllerAdvice
public class ObslugaBledow {

    @ExceptionHandler(BladOperacjiException.class)
    public String bladOperacji(BladOperacjiException e, Model model) {
        model.addAttribute("komunikat", e.getMessage());
        return "blad";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String zlyParametr(Model model) {
        model.addAttribute("komunikat", "Niepoprawny adres strony.");
        return "blad";
    }
}
