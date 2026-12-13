package pl.infpol.ewidencja.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Jedno wydanie urządzenia pracownikowi wraz z ewentualnym zwrotem. */
@Entity
@Table(name = "przekazanie")
public class Przekazanie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sprzet_id")
    private Sprzet sprzet;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pracownik_id")
    private Pracownik pracownik;

    @Column(name = "data_wydania", nullable = false)
    private LocalDateTime dataWydania;

    @Column(name = "data_zwrotu")
    private LocalDateTime dataZwrotu;

    @Enumerated(EnumType.STRING)
    @Column(name = "stan_przy_zwrocie", length = 20)
    private StanSprzetu stanPrzyZwrocie;

    @Column(length = 500)
    private String uwagi;

    public boolean isAktywne() {
        return dataZwrotu == null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Sprzet getSprzet() { return sprzet; }
    public void setSprzet(Sprzet sprzet) { this.sprzet = sprzet; }
    public Pracownik getPracownik() { return pracownik; }
    public void setPracownik(Pracownik pracownik) { this.pracownik = pracownik; }
    public LocalDateTime getDataWydania() { return dataWydania; }
    public void setDataWydania(LocalDateTime dataWydania) { this.dataWydania = dataWydania; }
    public LocalDateTime getDataZwrotu() { return dataZwrotu; }
    public void setDataZwrotu(LocalDateTime dataZwrotu) { this.dataZwrotu = dataZwrotu; }
    public StanSprzetu getStanPrzyZwrocie() { return stanPrzyZwrocie; }
    public void setStanPrzyZwrocie(StanSprzetu stanPrzyZwrocie) { this.stanPrzyZwrocie = stanPrzyZwrocie; }
    public String getUwagi() { return uwagi; }
    public void setUwagi(String uwagi) { this.uwagi = (uwagi == null || uwagi.isBlank()) ? null : uwagi.trim(); }
}
