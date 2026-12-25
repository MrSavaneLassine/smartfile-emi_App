package ma.emi.smartfile.domain;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name = "reservations")
public class Reservation {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String jeton;
  public String matricule;
  public LocalDate jour;
  public String creneauId;
  @Enumerated(EnumType.STRING) public Statut statut = Statut.VALIDE;
  public LocalDateTime creeLe;
  public LocalDateTime passeLe;
  public String agent;
}
