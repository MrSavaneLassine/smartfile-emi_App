package ma.emi.smartfile.web;
import ma.emi.smartfile.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class AuthController {
  private final AuthService auth;
  public AuthController(AuthService a) { auth = a; }
  @GetMapping("/login") public String login() { return "login"; }
  @GetMapping("/inscription") public String inscription() { return "inscription"; }
  @PostMapping("/inscription")
  public String inscrire(@RequestParam String email, @RequestParam String matricule, @RequestParam String nom, @RequestParam String prenom,
                         @RequestParam String motDePasse, @RequestParam(defaultValue = "false") boolean cgu, Model m) {
    try { auth.inscrire(email, matricule, nom, prenom, motDePasse, cgu); }
    catch (MetierException e) { m.addAttribute("erreur", e.getMessage()); m.addAttribute("code", e.code); m.addAttribute("email", email); return "inscription"; }
    m.addAttribute("titre", "Vérifiez votre boîte mail");
    m.addAttribute("texte", "Un lien de confirmation vient d’être envoyé à " + email + ". Il est obligatoire avant la première réservation.");
    return "message";
  }
  @GetMapping("/verifier")
  public String verifier(@RequestParam String token, Model m) {
    boolean ok = auth.verifier(token);
    m.addAttribute("titre", ok ? "Adresse confirmée" : "Lien invalide");
    m.addAttribute("texte", ok ? "Votre adresse est confirmée. Vous pouvez vous connecter." : "Ce lien n’est plus valable.");
    return "message";
  }
  @GetMapping("/mot-de-passe/oublie") public String oubli() { return "oubli"; }
  @PostMapping("/mot-de-passe/oublie")
  public String oubliPost(@RequestParam String email, Model m) {
    auth.demanderReinitialisation(email);
    m.addAttribute("titre", "Vérifiez votre boîte mail");
    m.addAttribute("texte", "Si cette adresse existe, un lien valable 1 heure vient d’être envoyé.");   // réponse identique
    return "message";
  }
  @GetMapping("/mot-de-passe/reinitialiser") public String reinit(@RequestParam String token, Model m) { m.addAttribute("token", token); return "reinit"; }
  @PostMapping("/mot-de-passe/reinitialiser")
  public String reinitPost(@RequestParam String token, @RequestParam String motDePasse, Model m) {
    try {
      boolean ok = auth.reinitialiser(token, motDePasse);
      m.addAttribute("titre", ok ? "Mot de passe modifié" : "Lien invalide");
      m.addAttribute("texte", ok ? "Vous pouvez vous connecter." : "Ce lien a expiré ou a déjà été utilisé.");
      return "message";
    } catch (MetierException e) { m.addAttribute("token", token); m.addAttribute("erreur", e.getMessage()); return "reinit"; }
  }
}
