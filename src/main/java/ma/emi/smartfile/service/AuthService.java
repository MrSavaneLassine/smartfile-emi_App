package ma.emi.smartfile.service;
import java.time.*;
import ma.emi.smartfile.domain.*;
import ma.emi.smartfile.regles.Jeton;
import ma.emi.smartfile.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
  private final UtilisateurRepo users; private final ParametresRepo params; private final PasswordEncoder enc;
  private final MailService mail; private final Clock clock; private final String base;
  public AuthService(UtilisateurRepo u, ParametresRepo p, PasswordEncoder e, MailService m, Clock c, @Value("${app.base-url}") String b) {
    users = u; params = p; enc = e; mail = m; clock = c; base = b;
  }
  @Transactional
  public void inscrire(String email, String matricule, String nom, String prenom, String mdp, boolean cgu) {
    email = email.trim().toLowerCase();
    boolean domaineOk = false;
    for (String d : params.findById(1).orElseThrow().domaine.split(","))
      if (email.endsWith("@" + d.trim().toLowerCase())) domaineOk = true;
    if (!domaineOk) throw new MetierException("DOMAINE", "Utilisez votre adresse institutionnelle");
    if (!cgu) throw new MetierException("CGU", "Vous devez accepter la notice d’information (loi 09-08)");
    if (mdp == null || mdp.length() < 8) throw new MetierException("MDP", "Le mot de passe doit contenir au moins 8 caractères");
    if (matricule == null || matricule.isBlank() || nom.isBlank() || prenom.isBlank()) throw new MetierException("CHAMPS", "Tous les champs sont obligatoires");
    if (users.existsByMatricule(matricule.trim())) throw new MetierException("MATRICULE", "Ce matricule est déjà utilisé");
    if (users.existsByEmailIgnoreCase(email)) throw new MetierException("EMAIL", "Un compte existe déjà avec cette adresse");
    Utilisateur u = new Utilisateur();
    u.email = email; u.matricule = matricule.trim(); u.nom = nom.trim(); u.prenom = prenom.trim();
    u.motDePasseHash = enc.encode(mdp); u.role = Role.ETUDIANT; u.cguAcceptee = true; u.verifToken = Jeton.token(24);
    users.save(u);
    mail.envoyer(email, "SmartFile EMI – confirmez votre adresse", "Cliquez pour confirmer : " + base + "/verifier?token=" + u.verifToken);
  }
  @Transactional
  public boolean verifier(String token) {
    return users.findByVerifToken(token).map(u -> { u.emailVerifie = true; u.verifToken = null; return true; }).orElse(false);
  }
  /** EF-03 : réponse identique que l'adresse existe ou non ; lien à usage unique valable 1 h. */
  @Transactional
  public void demanderReinitialisation(String email) {
    users.findByEmailIgnoreCase(email.trim()).ifPresent(u -> {
      u.resetToken = Jeton.token(24); u.resetExpire = LocalDateTime.now(clock).plusHours(1);
      mail.envoyer(u.email, "SmartFile EMI – réinitialisation du mot de passe", "Lien valable 1 h : " + base + "/mot-de-passe/reinitialiser?token=" + u.resetToken);
    });
  }
  @Transactional
  public boolean reinitialiser(String token, String mdp) {
    if (mdp == null || mdp.length() < 8) throw new MetierException("MDP", "Le mot de passe doit contenir au moins 8 caractères");
    return users.findByResetToken(token).filter(u -> u.resetExpire.isAfter(LocalDateTime.now(clock))).map(u -> {
      u.motDePasseHash = enc.encode(mdp); u.resetToken = null; u.resetExpire = null; u.tentativesEchec = 0; u.verrouJusqua = null; return true;
    }).orElse(false);
  }
}
