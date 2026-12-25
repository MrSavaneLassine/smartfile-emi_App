package ma.emi.smartfile.web;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.repo.*;
import ma.emi.smartfile.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class EtudiantController {
  private final UtilisateurRepo users; private final ReservationRepo resas; private final CreneauRepo creneaux;
  private final CreneauService cs; private final ReservationService rs; private final QrService qr; private final Clock clock;
  public EtudiantController(UtilisateurRepo u, ReservationRepo r, CreneauRepo c, CreneauService cs, ReservationService rs, QrService qr, Clock clock) {
    users = u; resas = r; creneaux = c; this.cs = cs; this.rs = rs; this.qr = qr; this.clock = clock;
  }
  private Utilisateur moi(Authentication a) { return users.findByEmailIgnoreCase(a.getName()).orElseThrow(); }
  /** Réservations non annulées à partir d'aujourd'hui : au plus une par jour (celle du jour et celle du prochain repas coexistent). */
  private List<Reservation> actives(Utilisateur u) {
    return resas.findByMatriculeAndJourGreaterThanEqualAndStatutNotOrderByJourAsc(u.matricule, LocalDate.now(clock), Statut.ANNULEE);
  }
  private static Optional<Reservation> pourJour(List<Reservation> l, LocalDate jour) { return l.stream().filter(r -> r.jour.equals(jour)).findFirst(); }
  private boolean modifiable(Reservation r) { return r.statut == Statut.VALIDE && !cs.limiteDepassee(r.jour); }
  /** Une réservation prête à afficher (accueil et ticket). */
  public record Vue(Reservation resa, Creneau creneau, String jour, boolean modifiable, String limite, String heurePasse, String qr) {}
  private Vue vue(Reservation r, boolean avecQr) {
    return new Vue(r, creneaux.findById(r.creneauId).orElseThrow(), jourFr(r.jour), modifiable(r), cs.limiteLibelle(r.jour),
        r.passeLe == null ? "" : r.passeLe.format(DateTimeFormatter.ofPattern("HH'h'mm")), avecQr ? qr.dataUri(r.jeton) : null);
  }
  private static String jourFr(LocalDate d) { return d.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH)); }
  private boolean role(Authentication a, String r) { return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals(r)); }

  @GetMapping("/")
  public String accueil(Authentication a, Model m) {
    if (role(a, "ROLE_ADMIN")) return "redirect:/admin";
    if (role(a, "ROLE_AGENT")) return "redirect:/scanner";
    Utilisateur u = moi(a);
    LocalDate jour = cs.jourReservable();
    m.addAttribute("prenom", u.prenom); m.addAttribute("emailVerifie", u.emailVerifie);
    m.addAttribute("jourLibelle", jourFr(jour)); m.addAttribute("limite", cs.limiteLibelle(jour));
    m.addAttribute("demainClos", !jour.equals(LocalDate.now(clock).plusDays(1)));
    List<Reservation> l = actives(u);
    m.addAttribute("vues", l.stream().map(r -> vue(r, false)).toList());
    m.addAttribute("peutReserver", pourJour(l, jour).isEmpty()); // une réservation d'aujourd'hui n'empêche pas de réserver le prochain repas
    return "accueil";
  }
  @GetMapping("/creneaux")
  public String grille(@RequestParam(defaultValue = "false") boolean changer, Authentication a, Model m) {
    Utilisateur u = moi(a);
    List<Reservation> l = actives(u);
    Optional<Reservation> r = changer ? l.stream().filter(this::modifiable).findFirst() : Optional.empty();
    if (changer && r.isEmpty()) return "redirect:/";
    LocalDate jour = r.map(x -> x.jour).orElseGet(cs::jourReservable);
    if (!changer && pourJour(l, jour).isPresent()) return "redirect:/";
    if (cs.limiteDepassee(jour)) return "redirect:/";
    m.addAttribute("creneaux", cs.genererPour(jour));
    m.addAttribute("jour", jour.toString()); m.addAttribute("jourLibelle", jourFr(jour));
    m.addAttribute("changer", changer); m.addAttribute("courant", r.map(x -> x.creneauId).orElse(""));
    return "creneaux";
  }
  @GetMapping("/recapitulatif")
  public String recap(@RequestParam String creneau, @RequestParam(defaultValue = "false") boolean changer, Authentication a, Model m) {
    Creneau c = creneaux.findById(creneau).orElseThrow();
    m.addAttribute("c", c); m.addAttribute("jourLibelle", jourFr(c.jour)); m.addAttribute("limite", cs.limiteLibelle(c.jour)); m.addAttribute("changer", changer);
    if (changer) pourJour(actives(moi(a)), c.jour).ifPresent(r -> m.addAttribute("resaId", r.id));
    return "recapitulatif";
  }
  @PostMapping("/reservations")
  public String reserver(@RequestParam String creneauId, Authentication a, Model m, RedirectAttributes ra) {
    try { return "redirect:/ticket#j-" + rs.reserver(moi(a), creneauId).jour; }
    catch (MetierException e) { return echec(e, creneauId, m, ra); }
  }
  @PostMapping("/reservations/changer")
  public String changer(@RequestParam Long resaId, @RequestParam String creneauId, Authentication a, Model m, RedirectAttributes ra) {
    try { rs.changer(moi(a), resaId, creneauId); return "redirect:/ticket"; }
    catch (MetierException e) { return echec(e, creneauId, m, ra); }
  }
  @PostMapping("/reservations/annuler")
  public String annuler(@RequestParam Long resaId, Authentication a, RedirectAttributes ra) {
    try { rs.annuler(moi(a), resaId); ra.addFlashAttribute("info", "Réservation annulée."); }
    catch (MetierException e) { ra.addFlashAttribute("erreur", e.getMessage()); }
    return "redirect:/";
  }
  /** Variante 4a : créneau devenu complet -> message + créneaux voisins. */
  private String echec(MetierException e, String creneauId, Model m, RedirectAttributes ra) {
    if (e.code.equals("COMPLET")) {
      Creneau c = creneaux.findById(creneauId).orElseThrow();
      List<Creneau> voisins = creneaux.findByJourOrderByHeureDebut(c.jour).stream().filter(x -> x.getPlaces() > 0)
          .sorted(Comparator.<Creneau>comparingLong(x -> Math.abs(Duration.between(x.heureDebut, c.heureDebut).toMinutes()))).limit(2).toList();
      m.addAttribute("message", e.getMessage()); m.addAttribute("voisins", voisins);
      return "complet";
    }
    ra.addFlashAttribute("erreur", e.getMessage());
    return "redirect:/";
  }
  @GetMapping("/ticket")
  public String ticket(Authentication a, Model m) {
    List<Reservation> l = actives(moi(a));
    if (l.isEmpty()) return "redirect:/";
    m.addAttribute("vues", l.stream().map(r -> vue(r, true)).toList());
    return "ticket";
  }
  /** Mise à jour des places : sondage toutes les 5 s (repli autorisé par EF-04 ; voir README pour passer en SSE). */
  public record CreneauDto(String id, int places, int capacite, String niveau) {}
  @GetMapping("/api/creneaux") @ResponseBody
  public List<CreneauDto> api(@RequestParam LocalDate jour) {
    return creneaux.findByJourOrderByHeureDebut(jour).stream().map(c -> new CreneauDto(c.id, c.getPlaces(), c.capacite, c.getNiveau())).toList();
  }
}
