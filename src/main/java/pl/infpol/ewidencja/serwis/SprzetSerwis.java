package pl.infpol.ewidencja.serwis;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.infpol.ewidencja.model.Kategoria;
import pl.infpol.ewidencja.model.Przekazanie;
import pl.infpol.ewidencja.model.Sprzet;
import pl.infpol.ewidencja.repozytorium.PrzekazanieRepozytorium;
import pl.infpol.ewidencja.repozytorium.SprzetRepozytorium;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SprzetSerwis {

    private final SprzetRepozytorium sprzety;
    private final PrzekazanieRepozytorium przekazania;

    public SprzetSerwis(SprzetRepozytorium sprzety, PrzekazanieRepozytorium przekazania) {
        this.sprzety = sprzety;
        this.przekazania = przekazania;
    }

    /**
     * Lista sprzętu z filtrami.
     *
     * @param fraza     fragment nazwy, numeru inwentarzowego albo seryjnego
     * @param kategoria kategoria albo null
     * @param status    "wolne", "wydane" albo null (wszystkie)
     */
    public List<WierszSprzetu> lista(String fraza, Kategoria kategoria, String status) {
        Specification<Sprzet> spec = Specification.where(null);
        if (fraza != null && !fraza.isBlank()) {
            String wzorzec = "%" + fraza.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.or(
                    cb.like(cb.lower(root.get("nazwa")), wzorzec),
                    cb.like(cb.lower(root.get("numerInwentarzowy")), wzorzec),
                    cb.like(cb.lower(root.get("numerSeryjny")), wzorzec)));
        }
        if (kategoria != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("kategoria"), kategoria));
        }

        Map<Long, Przekazanie> aktywne = przekazania.aktywne().stream()
                .collect(Collectors.toMap(p -> p.getSprzet().getId(), Function.identity()));

        return sprzety.findAll(spec).stream()
                .sorted(Comparator.comparing(Sprzet::getNumerInwentarzowy))
                .map(s -> new WierszSprzetu(s, aktywne.get(s.getId())))
                .filter(w -> status == null || status.isBlank()
                        || ("wolne".equals(status) && w.isWolne())
                        || ("wydane".equals(status) && !w.isWolne()))
                .toList();
    }
}
