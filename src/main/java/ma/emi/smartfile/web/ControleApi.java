package ma.emi.smartfile.web;
import java.util.*;
import ma.emi.smartfile.service.ControleService;
import ma.emi.smartfile.service.ControleService.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
@Controller
public class ControleApi {
  private final ControleService svc;
  public ControleApi(ControleService s) { svc = s; }
  @GetMapping("/scanner") public String page() { return "scanner"; }
  @PostMapping("/api/controle/scan") @ResponseBody
  public Verdict scan(@RequestBody Map<String, String> b, Authentication a) { return svc.scanner(b.get("contenu"), a.getName()); }
  @GetMapping("/api/controle/recherche") @ResponseBody
  public ResponseEntity<Fiche> recherche(@RequestParam String matricule) { return svc.recherche(matricule).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
  @PostMapping("/api/controle/matricule") @ResponseBody
  public Verdict matricule(@RequestBody Map<String, String> b, Authentication a) { return svc.parMatricule(b.get("matricule"), a.getName()); }
}
