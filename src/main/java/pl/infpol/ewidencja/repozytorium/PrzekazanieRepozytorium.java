package pl.infpol.ewidencja.repozytorium;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.infpol.ewidencja.model.Przekazanie;

import java.util.List;
import java.util.Optional;

public interface PrzekazanieRepozytorium extends JpaRepository<Przekazanie, Long> {

    boolean existsBySprzetIdAndDataZwrotuIsNull(Long sprzetId);

    long countByDataZwrotuIsNull();

    @Query("""
            select p from Przekazanie p join fetch p.pracownik pr join fetch pr.dzial
            where p.sprzet.id = :sprzetId order by p.dataWydania desc
            """)
    List<Przekazanie> historiaSprzetu(@Param("sprzetId") Long sprzetId);

    @Query("""
            select p from Przekazanie p join fetch p.sprzet
            where p.pracownik.id = :pracownikId order by p.dataWydania desc
            """)
    List<Przekazanie> historiaPracownika(@Param("pracownikId") Long pracownikId);

    @Query("select p from Przekazanie p join fetch p.pracownik where p.dataZwrotu is null")
    List<Przekazanie> aktywne();

    @Query("""
            select p from Przekazanie p join fetch p.sprzet join fetch p.pracownik pr join fetch pr.dzial
            where p.id = :id
            """)
    Optional<Przekazanie> szczegoly(@Param("id") Long id);

    @Query("""
            select p from Przekazanie p join fetch p.sprzet join fetch p.pracownik
            order by coalesce(p.dataZwrotu, p.dataWydania) desc
            """)
    List<Przekazanie> ostatnieOperacje(Pageable stronicowanie);
}
