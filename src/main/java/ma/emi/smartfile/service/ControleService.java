package ma.emi.smartfile.service;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.regles.ValidationAcces;
import ma.emi.smartfile.regles.ValidationAcces.*;
import ma.emi.smartfile.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** EF-11 à EF-14 : contrôle côté serveur, passage unique garanti par un UPDATE conditionnel (ENF-17). */
@Service
public class ControleService {
  public record Verdict(boolean accepte, String motif, String prenom, String creneau) {}
  public record Fiche(String prenom, String creneau, String statut) {}
  private final ReservationRepo resas; private final CreneauRepo creneaux; private final UtilisateurRepo users;
  private final CreneauService cs; private final JournalService journal; private final Clock clock;
  public ControleService(ReservationRepo r, CreneauRepo c, UtilisateurRepo u, CreneauService cs, JournalService j, Clock clock) {
    resas = r; creneaux = c; users = u; this.cs = cs; journal = j; this.clock = clock;
  }
  @Transactional
  public Verdict scanner(String contenu, String agent) {
    String code = contenu == null ? "" : contenu.trim();
    return valider(resas.findByJeton(code).orElse(null), "SCAN", code, agent);
  }
  @Transactional(readOnly = true)
  public Optional<Fiche> recherche(String matricule) {
    return resas.findFirstByMatriculeAndJourOrderByCreeLeDesc(matricule.trim(), LocalDate.now(clock)).map(r -> new Fiche(
        users.findByMatricule(r.matricule).map(u -> u.prenom).orElse("?"),
        creneaux.findById(r.creneauId).map(Creneau::getLibelle).orElse("?"), r.statut.name()));
  }
  @Transactional
  public Verdict parMatricule(String matricule, String agent) {
    Reservation r = resas.findFirstByMatriculeAndJourOrderByCreeLeDesc(matricule.trim(), LocalDate.now(clock)).orElse(null);
    return valider(r, "MATRICULE", matricule.trim(), agent);
  }
  private Verdict valider(Reservation r, String type, String ref, String agent) {
    LocalDateTime now = LocalDateTime.now(clock);
    Creneau c = r == null ? null : creneaux.findById(r.creneauId).orElse(null);
    Ticket t = (r == null || c == null) ? null : new Ticket(r.jour, r.statut, LocalDateTime.of(c.jour, c.heureDebut), c.dureeMin, r.passeLe);
    Resultat res = ValidationAcces.valider(t, now, cs.parametres().tolerance);
    if (res.accepte() && resas.marquerUtilisee(r.id, now, agent) == 0) {   // 0 ligne = quelqu'un a passé le même ticket entre-temps
      Reservation f = resas.findById(r.id).orElseThrow();
      res = new Resultat(false, "Ticket déjà utilisé à " + (f.passeLe == null ? "?" : f.passeLe.format(DateTimeFormatter.ofPattern("HH'h'mm"))));
    }
    journal.log(type, res.accepte() ? "ACCEPTE" : "REFUSE",
    res.accepte() ? null : res.motif().replaceAll("( ;.*| à .*)$", ""), agent, ref);
    if (!res.accepte()) return new Verdict(false, res.motif(), null, null);
    String prenom = users.findByMatricule(r.matricule).map(u -> u.prenom).orElse("");
    return new Verdict(true, res.motif(), prenom, c.getLibelle()); // seul le prénom est exposé (CT-05)
  }
}
