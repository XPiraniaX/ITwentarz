package pl.infpol.ewidencja.serwis;

import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import pl.infpol.ewidencja.model.Pracownik;
import pl.infpol.ewidencja.model.Przekazanie;
import pl.infpol.ewidencja.model.Sprzet;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;

/** Prosty protokół przekazania sprzętu w PDF (szablon jednej strony A4). */
@Service
public class ProtokolPdfSerwis {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATA_GODZ = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm");
    private static final Color SZARY = new Color(235, 235, 235);

    private final BaseFont czcionka;
    private final BaseFont czcionkaPogrubiona;

    public ProtokolPdfSerwis() {
        this.czcionka = wczytaj("fonts/DejaVuSans.ttf");
        this.czcionkaPogrubiona = wczytaj("fonts/DejaVuSans-Bold.ttf");
    }

    public static String numerProtokolu(Przekazanie p) {
        return "P/" + p.getDataWydania().getYear() + "/" + String.format("%05d", p.getId());
    }

    public byte[] generuj(Przekazanie p) {
        Font tytul = new Font(czcionkaPogrubiona, 16);
        Font naglowek = new Font(czcionkaPogrubiona, 11);
        Font zwykla = new Font(czcionka, 10);
        Font mala = new Font(czcionka, 8, Font.NORMAL, Color.GRAY);

        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        Document dok = new Document(PageSize.A4, 56, 56, 56, 56);
        PdfWriter.getInstance(dok, bufor);
        dok.open();

        Sprzet s = p.getSprzet();
        Pracownik pr = p.getPracownik();

        Paragraph t = new Paragraph("PROTOKÓŁ PRZEKAZANIA SPRZĘTU", tytul);
        t.setAlignment(Element.ALIGN_CENTER);
        dok.add(t);
        Paragraph nr = new Paragraph("nr " + numerProtokolu(p) + " z dnia " + p.getDataWydania().format(DATA), zwykla);
        nr.setAlignment(Element.ALIGN_CENTER);
        nr.setSpacingAfter(20);
        dok.add(nr);

        dok.add(new Paragraph("Strony protokołu", naglowek));
        PdfPTable strony = tabela(2, new float[]{1, 2});
        wiersz(strony, "Przekazujący", "Dział IT (administrator ewidencji)", zwykla);
        wiersz(strony, "Przyjmujący", pr.getImieINazwisko(), zwykla);
        wiersz(strony, "Dział", pr.getDzial().getNazwa(), zwykla);
        wiersz(strony, "Stanowisko", pr.getStanowisko() == null ? "" : pr.getStanowisko(), zwykla);
        dok.add(strony);

        dok.add(new Paragraph("Przekazywane urządzenie", naglowek));
        PdfPTable urz = tabela(2, new float[]{1, 2});
        wiersz(urz, "Nazwa", s.getNazwa(), zwykla);
        wiersz(urz, "Kategoria", s.getKategoria().getEtykieta(), zwykla);
        wiersz(urz, "Numer inwentarzowy", s.getNumerInwentarzowy(), zwykla);
        wiersz(urz, "Numer seryjny", s.getNumerSeryjny(), zwykla);
        wiersz(urz, "Data zakupu", s.getDataZakupu().format(DATA), zwykla);
        wiersz(urz, "Koniec gwarancji", s.getKoniecGwarancji().format(DATA), zwykla);
        wiersz(urz, "Data i godzina wydania", p.getDataWydania().format(DATA_GODZ), zwykla);
        dok.add(urz);

        Paragraph oswiadczenie = new Paragraph(
                "Przyjmujący potwierdza odbiór wymienionego urządzenia w stanie sprawnym i zobowiązuje się "
                        + "do korzystania z niego zgodnie z przeznaczeniem oraz do zwrotu na każde wezwanie "
                        + "pracodawcy, najpóźniej w dniu zakończenia pracy.", zwykla);
        oswiadczenie.setSpacingBefore(6);
        oswiadczenie.setSpacingAfter(10);
        dok.add(oswiadczenie);

        if (!p.isAktywne()) {
            dok.add(new Paragraph("Adnotacja o zwrocie", naglowek));
            PdfPTable zw = tabela(2, new float[]{1, 2});
            wiersz(zw, "Data zwrotu", p.getDataZwrotu().format(DATA_GODZ), zwykla);
            wiersz(zw, "Stan przy zwrocie", p.getStanPrzyZwrocie().getEtykieta(), zwykla);
            wiersz(zw, "Uwagi", p.getUwagi() == null ? "brak" : p.getUwagi(), zwykla);
            dok.add(zw);
        }

        PdfPTable podpisy = new PdfPTable(2);
        podpisy.setWidthPercentage(100);
        podpisy.setSpacingBefore(50);
        podpisy.addCell(podpis("podpis przekazującego", zwykla));
        podpisy.addCell(podpis("podpis przyjmującego", zwykla));
        dok.add(podpisy);

        Paragraph stopka = new Paragraph("Dokument wygenerowany w Systemie Ewidencji Zasobów Informatycznych", mala);
        stopka.setSpacingBefore(40);
        stopka.setAlignment(Element.ALIGN_CENTER);
        dok.add(stopka);

        dok.close();
        return bufor.toByteArray();
    }

    private PdfPTable tabela(int kolumny, float[] szerokosci) {
        PdfPTable t = new PdfPTable(kolumny);
        t.setWidthPercentage(100);
        t.setWidths(szerokosci);
        t.setSpacingBefore(6);
        t.setSpacingAfter(14);
        return t;
    }

    private void wiersz(PdfPTable t, String etykieta, String wartosc, Font f) {
        PdfPCell e = new PdfPCell(new Phrase(etykieta, f));
        e.setBackgroundColor(SZARY);
        e.setPadding(6);
        PdfPCell w = new PdfPCell(new Phrase(wartosc, f));
        w.setPadding(6);
        t.addCell(e);
        t.addCell(w);
    }

    private PdfPCell podpis(String opis, Font f) {
        Paragraph tekst = new Paragraph("..............................................\n" + opis, f);
        tekst.setAlignment(Element.ALIGN_CENTER);
        PdfPCell c = new PdfPCell();
        c.addElement(tekst);
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        return c;
    }

    private static BaseFont wczytaj(String sciezka) {
        try (InputStream in = new ClassPathResource(sciezka).getInputStream()) {
            byte[] dane = in.readAllBytes();
            return BaseFont.createFont(sciezka, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, dane, null);
        } catch (IOException e) {
            throw new UncheckedIOException("Nie można wczytać czcionki " + sciezka, e);
        }
    }
}
