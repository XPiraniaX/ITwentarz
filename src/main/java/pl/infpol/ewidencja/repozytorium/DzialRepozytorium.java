package pl.infpol.ewidencja.repozytorium;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.infpol.ewidencja.model.Dzial;

import java.util.List;

public interface DzialRepozytorium extends JpaRepository<Dzial, Long> {

    List<Dzial> findAllByOrderByNazwaAsc();

    boolean existsByNazwaIgnoreCase(String nazwa);

    boolean existsByNazwaIgnoreCaseAndIdNot(String nazwa, Long id);

    @Query("select d.id, count(p) from Dzial d left join Pracownik p on p.dzial = d group by d.id")
    List<Object[]> liczbaPracownikowWDzialach();
}
