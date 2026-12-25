package ma.emi.smartfile.service;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.regles.HeureLimite;
import ma.emi.smartfile.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CreneauService {
  private final CreneauRepo repo; private final ParametresRepo params; private final Clock clock;
  public CreneauService(CreneauRepo r, ParametresRepo p, Clock c) { repo = r; params = p; clock = c; }
  public Clock horloge() { return clock; }
  public Parametres parametres() { return params.findById(1).orElseThrow(); }

  public boolean limiteDepassee(LocalDate jour) {
    Parametres p = parametres();
    return HeureLimite.depassee(clock.instant(), jour, p.heureLimite, p.joursAvantLimite, clock.getZone());
  }
  public String limiteLibelle(LocalDate jour) {
    Parametres p = parametres();
    return HeureLimite.libelle(jour, p.heureLimite, p.joursAvantLimite, clock.getZone());
  }
  /** Premier jour dont l'heure limite n'est pas atteinte (en pratique : le lendemain). */
  public LocalDate jourReservable() {
    LocalDate t = LocalDate.now(clock);
    for (int i = 1; i <= 9; i++) if (!limiteDepassee(t.plusDays(i))) return t.plusDays(i);
    return t.plusDays(9);
  }
  /** EF-16 : génération idempotente, identifiant déterministe AAAAMMJJ-HHMM. Ne touche jamais aux créneaux existants. */
  @Transactional
  public List<Creneau> genererPour(LocalDate jour) {
    Parametres p = parametres();
    for (LocalTime t = p.heureOuverture; !t.plusMinutes(p.dureeCreneau).isAfter(p.heureFermeture); t = t.plusMinutes(p.dureeCreneau)) {
      String id = jour.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + t.format(DateTimeFormatter.ofPattern("HHmm"));
      if (!repo.existsById(id)) {
        Creneau c = new Creneau();
        c.id = id; c.jour = jour; c.heureDebut = t; c.dureeMin = p.dureeCreneau; c.capacite = p.capaciteDefaut;
        repo.save(c);
      }
    }
    return repo.findByJourOrderByHeureDebut(jour);
  }
}
