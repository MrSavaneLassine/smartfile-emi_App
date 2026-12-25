package ma.emi.smartfile.service;
import java.time.*;
import java.util.*;
import ma.emi.smartfile.domain.Creneau;
import ma.emi.smartfile.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** EF-17 : agrégations à partir des compteurs des créneaux et d'un GROUP BY sur le journal (R-08). */
@Service
public class StatsService {
  public record Ligne(String libelle, int capacite, int reservations, int passages, double presence) {}
  public record Motif(String motif, long n, int pct) {}
  public record Dash(List<Ligne> lignes, int reservations, int passages, double presence, double conformite, List<Motif> refus, int capaciteMax) {}
  private final CreneauRepo creneaux; private final ReservationRepo resas; private final JournalRepo journal;
  public StatsService(CreneauRepo c, ReservationRepo r, JournalRepo j) { creneaux = c; resas = r; journal = j; }
  @Transactional(readOnly = true)
  public Dash dashboard(LocalDate jour) {
    Map<String, Integer> pass = new HashMap<>();
    for (Object[] o : resas.passagesParCreneau(jour)) pass.put((String) o[0], ((Long) o[1]).intValue());
    List<Ligne> lignes = new ArrayList<>(); int tr = 0, tp = 0, cap = 0;
    for (Creneau c : creneaux.findByJourOrderByHeureDebut(jour)) {
      int p = pass.getOrDefault(c.id, 0);
      lignes.add(new Ligne(c.getLibelle(), c.capacite, c.nbReservations, p, c.nbReservations == 0 ? 0 : p * 1000 / c.nbReservations / 10.0));
      tr += c.nbReservations; tp += p; cap = Math.max(cap, c.capacite);
    }
    LocalDateTime a = jour.atStartOfDay(), b = a.plusDays(1);
    long ok = journal.countByTypeEvenementAndResultatAndHorodatageBetween("SCAN", "ACCEPTE", a, b) + journal.countByTypeEvenementAndResultatAndHorodatageBetween("MATRICULE", "ACCEPTE", a, b);
    long ko = journal.countByTypeEvenementAndResultatAndHorodatageBetween("SCAN", "REFUSE", a, b) + journal.countByTypeEvenementAndResultatAndHorodatageBetween("MATRICULE", "REFUSE", a, b);
    List<Object[]> brut = journal.refusParMotif(a, b);
    long max = brut.stream().mapToLong(o -> (Long) o[1]).max().orElse(1);
    List<Motif> refus = brut.stream().map(o -> new Motif(String.valueOf(o[0]), (Long) o[1], (int) ((Long) o[1] * 100 / max))).toList();
    return new Dash(lignes, tr, tp, tr == 0 ? 0 : tp * 1000 / tr / 10.0, ok + ko == 0 ? 0 : ok * 1000 / (ok + ko) / 10.0, refus, cap);
  }
}
