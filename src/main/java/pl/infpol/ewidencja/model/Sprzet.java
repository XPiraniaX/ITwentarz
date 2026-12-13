package pl.infpol.ewidencja.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "sprzet")
public class Sprzet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nazwa jest wymagana")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nazwa;

    @NotNull(message = "Wybierz kategorię")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Kategoria kategoria;

    @NotBlank(message = "Numer inwentarzowy jest wymagany")
    @Size(max = 30)
    @Column(name = "numer_inwentarzowy", nullable = false, unique = true, length = 30)
    private String numerInwentarzowy;

    @NotBlank(message = "Numer seryjny jest wymagany")
    @Size(max = 60)
    @Column(name = "numer_seryjny", nullable = false, unique = true, length = 60)
    private String numerSeryjny;

    @NotNull(message = "Data zakupu jest wymagana")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "data_zakupu", nullable = false)
    private LocalDate dataZakupu;

    @NotNull(message = "Koniec gwarancji jest wymagany")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "koniec_gwarancji", nullable = false)
    private LocalDate koniecGwarancji;

    @AssertTrue(message = "Koniec gwarancji nie może być wcześniej niż data zakupu")
    public boolean isGwarancjaPoZakupie() {
        return dataZakupu == null || koniecGwarancji == null || !koniecGwarancji.isBefore(dataZakupu);
    }

    public boolean isGwarancjaAktywna() {
        return koniecGwarancji != null && !koniecGwarancji.isBefore(LocalDate.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNazwa() { return nazwa; }
    public void setNazwa(String nazwa) { this.nazwa = nazwa; }
    public Kategoria getKategoria() { return kategoria; }
    public void setKategoria(Kategoria kategoria) { this.kategoria = kategoria; }
    public String getNumerInwentarzowy() { return numerInwentarzowy; }
    public void setNumerInwentarzowy(String v) { this.numerInwentarzowy = v == null ? null : v.trim(); }
    public String getNumerSeryjny() { return numerSeryjny; }
    public void setNumerSeryjny(String v) { this.numerSeryjny = v == null ? null : v.trim(); }
    public LocalDate getDataZakupu() { return dataZakupu; }
    public void setDataZakupu(LocalDate dataZakupu) { this.dataZakupu = dataZakupu; }
    public LocalDate getKoniecGwarancji() { return koniecGwarancji; }
    public void setKoniecGwarancji(LocalDate koniecGwarancji) { this.koniecGwarancji = koniecGwarancji; }
}
