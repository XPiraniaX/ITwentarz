package pl.infpol.ewidencja.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import pl.infpol.ewidencja.model.Sprzet;

import java.time.LocalDate;
import java.util.List;

public interface SprzetRepozytorium extends JpaRepository<Sprzet, Long>, JpaSpecificationExecutor<Sprzet> {

    boolean existsByNumerInwentarzowyIgnoreCase(String numer);

    boolean existsByNumerInwentarzowyIgnoreCaseAndIdNot(String numer, Long id);

    boolean existsByNumerSeryjnyIgnoreCase(String numer);

    boolean existsByNumerSeryjnyIgnoreCaseAndIdNot(String numer, Long id);

    long countByKoniecGwarancjiBetween(LocalDate od, LocalDate doDnia);

    @Query("""
            select s from Sprzet s
            where not exists (select p from Przekazanie p where p.sprzet = s and p.dataZwrotu is null)
            order by s.kategoria, s.nazwa, s.numerInwentarzowy
            """)
    List<Sprzet> wolne();
}
