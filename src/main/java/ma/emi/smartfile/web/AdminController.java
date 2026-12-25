package ma.emi.smartfile.web;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.time.*;
import java.util.*;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.regles.ParametresValidateur;
import ma.emi.smartfile.repo.*;
import ma.emi.smartfile.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin")
public class AdminController {
  private final CreneauService cs; private final StatsService stats; private final ParametresRepo params; private final CreneauRepo creneaux;
  private final ReservationRepo resas; private final UtilisateurRepo users; private final JournalService journal; private final Clock clock;
  public AdminController(CreneauService cs, StatsService s, ParametresRepo p, CreneauRepo c, ReservationRepo r, UtilisateurRepo u, JournalService j, Clock clock) {
    this.cs = cs; stats = s; params = p; creneaux = c; resas = r; users = u; journal = j; this.clock = clock;
  }
  @GetMapping public String index() { return "redirect:/admin/dashboard"; }

  @GetMapping("/dashboard")
  public String dashboard(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour, Model m) {
    LocalDate j = jour == null ? LocalDate.now(clock) : jour;
    m.addAttribute("jour", j); m.addAttribute("d", stats.dashboard(j)); m.addAttribute("maj", LocalTime.now(clock).withNano(0));
    return "admin/dashboard";
  }
  @GetMapping("/parametres")
  public String parametres(Model m) {
    LocalDate j = cs.jourReservable();
    m.addAttribute("p", cs.parametres()); m.addAttribute("jour", j); m.addAttribute("creneaux", cs.genererPour(j));
    return "admin/parametres";
  }
  @PostMapping("/parametres")
  public String enregistrer(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime ouverture,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime fermeture,
                            @RequestParam int duree, @RequestParam int capacite,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime heureLimite,
                            @RequestParam int joursAvant, @RequestParam int tolerance, @RequestParam String domaine,
                            Authentication a, RedirectAttributes ra) {
    List<String> err = ParametresValidateur.valider(ouverture, fermeture, duree, capacite, joursAvant, tolerance, domaine);
    if (!err.isEmpty()) { ra.addFlashAttribute("erreurs", err); return "redirect:/admin/parametres"; }
    Parametres p = cs.parametres();
    p.heureOuverture = ouverture; p.heureFermeture = fermeture; p.dureeCreneau = duree; p.capaciteDefaut = capacite;
    p.heureLimite = heureLimite; p.joursAvantLimite = joursAvant; p.tolerance = tolerance; p.domaine = domaine.trim();
    params.save(p);
    journal.log("PARAMETRES", "INFO", "modification", a.getName(), null);
    ra.addFlashAttribute("info", "Paramètres enregistrés. Ils s’appliquent aux jours dont l’heure limite n’est pas atteinte.");
    return "redirect:/admin/parametres";
  }
  @PostMapping("/creneaux/capacite") @Transactional
  public String capacite(@RequestParam String id, @RequestParam int capacite, Authentication a, RedirectAttributes ra) {
    Creneau c = creneaux.verrouiller(id).orElseThrow();
    if (capacite < 1 || capacite > 500) ra.addFlashAttribute("erreurs", List.of("Capacité : entre 1 et 500."));
    else if (capacite < c.nbReservations) ra.addFlashAttribute("erreurs", List.of("Modification refusée : " + c.nbReservations + " réservations déjà prises sur ce créneau."));
    else { c.capacite = capacite; journal.log("CAPACITE", "INFO", id + "=" + capacite, a.getName(), id); ra.addFlashAttribute("info", "Capacité mise à jour."); }
    return "redirect:/admin/parametres";
  }
  @GetMapping("/comptes") public String comptes(Model m) { m.addAttribute("comptes", users.findAll()); m.addAttribute("roles", Role.values()); return "admin/comptes"; }
  @PostMapping("/comptes/role") @Transactional
  public String role(@RequestParam Long id, @RequestParam Role role, Authentication a, RedirectAttributes ra) {
    Utilisateur u = users.findById(id).orElseThrow();
    if (u.email.equalsIgnoreCase(a.getName())) ra.addFlashAttribute("erreurs", List.of("Vous ne pouvez pas modifier votre propre rôle."));
    else { u.role = role; journal.log("ROLE", "INFO", u.email + "=" + role, a.getName(), null); ra.addFlashAttribute("info", "Rôle modifié."); }
    return "redirect:/admin/comptes";
  }
  /** EF-18 : UTF-8 avec BOM, séparateur « ; », journalisé, réservé à l'administrateur. */
  @GetMapping("/export.csv")
  public void export(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate jour, HttpServletResponse rs, Authentication a) throws IOException {
    LocalDate j = jour == null ? LocalDate.now(clock) : jour;
    rs.setCharacterEncoding("UTF-8"); rs.setContentType("text/csv; charset=UTF-8");
    rs.setHeader("Content-Disposition", "attachment; filename=reservations-" + j + ".csv");
    PrintWriter w = rs.getWriter();
    w.write('\uFEFF'); w.print("matricule;nom;prenom;creneau;statut;heure_creation;heure_passage\r\n");
    for (Reservation r : resas.findByJourAndStatutNotOrderByCreneauId(j, Statut.ANNULEE)) {
      Utilisateur u = users.findByMatricule(r.matricule).orElse(new Utilisateur());
      w.print(String.join(";", r.matricule, nvl(u.nom), nvl(u.prenom), r.creneauId, r.statut.name(), String.valueOf(r.creeLe), r.passeLe == null ? "" : r.passeLe.toString()) + "\r\n");
    }
    w.flush();
    journal.log("EXPORT", "INFO", j.toString(), a.getName(), null);
  }
  private static String nvl(String s) { return s == null ? "" : s.replace(";", ","); }
}
