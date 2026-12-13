package pl.infpol.ewidencja.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "pracownik")
public class Pracownik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Imię jest wymagane")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String imie;

    @NotBlank(message = "Nazwisko jest wymagane")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String nazwisko;

    @Size(max = 100)
    private String stanowisko;

    @Email(message = "Niepoprawny adres e-mail")
    @Size(max = 120)
    @Column(unique = true)
    private String email;

    @NotNull(message = "Wybierz dział")
    @ManyToOne(optional = false)
    @JoinColumn(name = "dzial_id")
    private Dzial dzial;

    public String getImieINazwisko() {
        return imie + " " + nazwisko;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }
    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }
    public String getStanowisko() { return stanowisko; }
    public void setStanowisko(String stanowisko) { this.stanowisko = stanowisko; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = (email == null || email.isBlank()) ? null : email.trim(); }
    public Dzial getDzial() { return dzial; }
    public void setDzial(Dzial dzial) { this.dzial = dzial; }
}
