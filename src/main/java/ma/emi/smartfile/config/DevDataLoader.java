package ma.emi.smartfile.config;
import java.time.*;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.repo.UtilisateurRepo;
import ma.emi.smartfile.service.CreneauService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
/** Données de démonstration (app.dev-data=true) : premier admin, un agent, des étudiants fictifs. Jamais en production. */
@Component
public class DevDataLoader implements ApplicationRunner {
  private final UtilisateurRepo users; private final PasswordEncoder enc; private final CreneauService creneaux; private final boolean actif;
  public DevDataLoader(UtilisateurRepo u, PasswordEncoder e, CreneauService c, @Value("${app.dev-data}") boolean actif) { users = u; enc = e; creneaux = c; this.actif = actif; }
  @Override public void run(ApplicationArguments args) {
    if (!actif) return;
    creer("admin@emi.ac.ma", null, "Admin", "Gérant", Role.ADMIN);
    creer("agent@emi.ac.ma", null, "Agent", "Karim", Role.AGENT);
    for (int i = 1; i <= 5; i++) creer("etudiant" + i + "@student.emi.ac.ma", "M" + (1000 + i), "Étudiant" + i, "Sara" + i, Role.ETUDIANT);
    creneaux.genererPour(creneaux.jourReservable());
    creneaux.genererPour(LocalDate.now(creneaux.horloge())); // pour tester le contrôle le jour même
  }
  private void creer(String email, String matricule, String nom, String prenom, Role role) {
    if (users.existsByEmailIgnoreCase(email)) return;
    Utilisateur u = new Utilisateur();
    u.email = email; u.matricule = matricule; u.nom = nom; u.prenom = prenom; u.role = role;
    u.motDePasseHash = enc.encode("lsimis2028"); u.emailVerifie = true; u.cguAcceptee = true;
    users.save(u);
  }
}
