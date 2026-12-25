package ma.emi.smartfile.domain;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "utilisateurs")
public class Utilisateur {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String matricule;
  public String nom;
  public String prenom;
  public String email;
  public String motDePasseHash;
  @Enumerated(EnumType.STRING) public Role role = Role.ETUDIANT;
  public boolean emailVerifie;
  public String verifToken;
  public int tentativesEchec;
  public LocalDateTime verrouJusqua;
  public String resetToken;
  public LocalDateTime resetExpire;
  public boolean cguAcceptee;
  public LocalDateTime creeLe = LocalDateTime.now();
}
