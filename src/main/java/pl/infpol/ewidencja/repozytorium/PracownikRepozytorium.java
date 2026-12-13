package pl.infpol.ewidencja.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.infpol.ewidencja.model.Pracownik;

import java.util.List;

public interface PracownikRepozytorium extends JpaRepository<Pracownik, Long> {

    @Query("""
            select p from Pracownik p join fetch p.dzial d
            where lower(concat(p.imie, ' ', p.nazwisko, ' ', coalesce(p.stanowisko, ''), ' ', d.nazwa)) like :wzorzec
            order by p.nazwisko, p.imie
            """)
    List<Pracownik> szukaj(@Param("wzorzec") String wzorzec);

    @Query("select p from Pracownik p join fetch p.dzial order by p.nazwisko, p.imie")
    List<Pracownik> wszyscyPosortowani();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
