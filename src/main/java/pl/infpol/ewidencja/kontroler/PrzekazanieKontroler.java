package pl.infpol.ewidencja.kontroler;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.infpol.ewidencja.model.Przekazanie;
import pl.infpol.ewidencja.model.StanSprzetu;
import pl.infpol.ewidencja.repozytorium.PracownikRepozytorium;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.repozytorium.SprzetRepozytorium;
import pl.infpol.ewidencja.serwis.BladOperacjiException;
import pl.infpol.ewidencja.serwis.ProtokolPdfSerwis;
import pl.infpol.ewidencja.serwis.PrzekazanieSerwis;

@Controller
public class PrzekazanieKontroler {

    private final PrzekazanieSerwis serwis;
    private final PrzekazanieRepozytorium przekazania;
    private final SprzetRepozytorium sprzety;
    private final PracownikRepozytorium pracownicy;
    private final ProtokolPdfSerwis protokoly;

    public PrzekazanieKontroler(PrzekazanieSerwis serwis, PrzekazanieRepozytorium przekazania,
                                SprzetRepozytorium sprzety, PracownikRepozytorium pracownicy,
                                ProtokolPdfSerwis protokoly) {
        this.serwis = serwis;
        this.przekazania = przekazania;
        this.sprzety = sprzety;
        this.pracownicy = pracownicy;
        this.protokoly = protokoly;
    }

    @GetMapping("/wydanie")
    public String formularzWydania(@RequestParam(required = false) Long sprzetId, Model model) {
        model.addAttribute("wolne", sprzety.wolne());
        model.addAttribute("pracownicy", pracownicy.wszyscyPosortowani());
        model.addAttribute("wybranySprzet", sprzetId);
        return "przekazania/wydanie";
    }

    @PostMapping("/wydanie")
    public String wydaj(@RequestParam(required = false) Long sprzetId,
                        @RequestParam(required = false) Long pracownikId,
                        RedirectAttributes przekierowanie) {
        try {
            Przekazanie p = serwis.wydaj(sprzetId, pracownikId);
            przekierowanie.addFlashAttribute("sukces", "Wydano urządzenie. Protokół jest gotowy do pobrania.");
            return "redirect:/przekazania/" + p.getId();
        } catch (BladOperacjiException e) {
            przekierowanie.addFlashAttribute("blad", e.getMessage());
            return "redirect:/wydanie" + (sprzetId != null ? "?sprzetId=" + sprzetId : "");
        }
    }

    @GetMapping("/przekazania")
    public String historia(Model model) {
        model.addAttribute("operacje", przekazania.ostatnieOperacje(PageRequest.of(0, 300)));
        return "przekazania/lista";
    }

    @GetMapping("/przekazania/{id}")
    public String szczegoly(@PathVariable Long id, Model model) {
        Przekazanie p = przekazania.szczegoly(id)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono przekazania."));
        model.addAttribute("p", p);
        model.addAttribute("numer", ProtokolPdfSerwis.numerProtokolu(p));
        return "przekazania/szczegoly";
    }

    @GetMapping("/przekazania/{id}/zwrot")
    public String formularzZwrotu(@PathVariable Long id, Model model, RedirectAttributes przekierowanie) {
        Przekazanie p = przekazania.szczegoly(id)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono przekazania."));
        if (!p.isAktywne()) {
            przekierowanie.addFlashAttribute("blad", "To urządzenie nie jest wydane, więc nie można go zwrócić.");
            return "redirect:/przekazania/" + id;
        }
        model.addAttribute("p", p);
        return "przekazania/zwrot";
    }

    @PostMapping("/przekazania/{id}/zwrot")
    public String zwroc(@PathVariable Long id,
                        @RequestParam(required = false) StanSprzetu stan,
                        @RequestParam(required = false) String uwagi,
                        RedirectAttributes przekierowanie) {
        try {
            Przekazanie p = serwis.zwroc(id, stan, uwagi);
            przekierowanie.addFlashAttribute("sukces", "Zarejestrowano zwrot. Urządzenie jest znowu dostępne.");
            return "redirect:/sprzet/" + p.getSprzet().getId();
        } catch (BladOperacjiException e) {
            przekierowanie.addFlashAttribute("blad", e.getMessage());
            return "redirect:/przekazania/" + id + "/zwrot";
        }
    }

    @GetMapping("/przekazania/{id}/protokol.pdf")
    public ResponseEntity<byte[]> protokol(@PathVariable Long id) {
        Przekazanie p = przekazania.szczegoly(id)
                .orElseThrow(() -> new BladOperacjiException("Nie znaleziono przekazania."));
        String plik = "protokol-" + ProtokolPdfSerwis.numerProtokolu(p).replace('/', '-') + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(plik).build().toString())
                .body(protokoly.generuj(p));
    }
}
