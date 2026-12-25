package ma.emi.smartfile.service;
import jakarta.persistence.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.regles.Jeton;
import ma.emi.smartfile.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** EF-05 à EF-09 : toute écriture = une transaction, créneau verrouillé (SELECT ... FOR UPDATE), heure serveur. */
@Service
public class ReservationService {
  private final CreneauRepo creneaux; private final ReservationRepo resas; private final VerrouRepo verrous;
  private final CreneauService cs; private final Clock clock;
  @PersistenceContext private EntityManager em;
  public ReservationService(CreneauRepo c, ReservationRepo r, VerrouRepo v, CreneauService cs, Clock clock) {
    creneaux = c; resas = r; verrous = v; this.cs = cs; this.clock = clock;
  }
  private static String idVerrou(String matricule, LocalDate jour) { return matricule + "_" + jour.format(DateTimeFormatter.BASIC_ISO_DATE); }
  private void verifierLimite(LocalDate jour) {
    if (cs.limiteDepassee(jour)) throw new MetierException("LIMITE", "Les modifications étaient possibles jusqu’au " + cs.limiteLibelle(jour));
  }
  private Creneau verrouiller(String id) {
    return creneaux.verrouiller(id).orElseThrow(() -> new MetierException("INCONNU", "Créneau introuvable"));
  }
  @Transactional
  public Reservation reserver(Utilisateur u, String creneauId) {
    if (!u.emailVerifie) throw new MetierException("EMAIL", "Confirmez d’abord votre adresse e-mail (lien reçu par courriel)");
    Creneau c = verrouiller(creneauId);
    verifierLimite(c.jour);
    String vid = idVerrou(u.matricule, c.jour);
    if (verrous.existsById(vid)) throw new MetierException("DEJA", "Vous avez déjà une réservation pour ce jour");
    if (c.nbReservations >= c.capacite) throw new MetierException("COMPLET", "Ce créneau vient d’être complet, choisissez-en un autre");
    Reservation r = new Reservation();
    r.jeton = Jeton.generer(); r.matricule = u.matricule; r.jour = c.jour; r.creneauId = c.id; r.statut = Statut.VALIDE;
    r.creeLe = LocalDateTime.now(clock);
    resas.save(r);
    Verrou v = new Verrou(); v.id = vid; v.reservationId = r.id;
    em.persist(v);               // INSERT strict : la clé primaire refuse tout doublon
    c.nbReservations++;
    return r;
  }
  @Transactional
  public void changer(Utilisateur u, Long resaId, String nouveauId) {
    Reservation r = resas.findById(resaId).filter(x -> x.matricule.equals(u.matricule)).orElseThrow(() -> new MetierException("INCONNU", "Réservation introuvable"));
    if (r.creneauId.equals(nouveauId)) return;
    Map<String, Creneau> m = new HashMap<>();
    for (String id : List.of(r.creneauId, nouveauId).stream().sorted().toList()) m.put(id, verrouiller(id)); // ordre déterministe : pas d'interblocage
    em.refresh(r);
    if (r.statut != Statut.VALIDE) throw new MetierException("STATUT", "Cette réservation n’est plus modifiable");
    verifierLimite(r.jour);
    Creneau ancien = m.get(r.creneauId), nouveau = m.get(nouveauId);
    if (!nouveau.jour.equals(r.jour)) throw new MetierException("JOUR", "Le créneau doit être du même jour");
    if (nouveau.nbReservations >= nouveau.capacite) throw new MetierException("COMPLET", "Ce créneau vient d’être complet, choisissez-en un autre");
    ancien.nbReservations--; nouveau.nbReservations++;
    r.creneauId = nouveauId;     // le jeton (QR code) reste identique
  }
  @Transactional
  public void annuler(Utilisateur u, Long resaId) {
    Reservation r = resas.findById(resaId).filter(x -> x.matricule.equals(u.matricule)).orElseThrow(() -> new MetierException("INCONNU", "Réservation introuvable"));
    Creneau c = verrouiller(r.creneauId);
    em.refresh(r);
    if (r.statut != Statut.VALIDE) throw new MetierException("STATUT", "Cette réservation n’est plus annulable");
    verifierLimite(r.jour);
    r.statut = Statut.ANNULEE; c.nbReservations--;
    verrous.deleteById(idVerrou(r.matricule, r.jour)); // le verrou est libéré dans la même transaction
  }
}
