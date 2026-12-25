package ma.emi.smartfile.domain;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "journal")
public class JournalControle {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String typeEvenement;
  public String resultat;
  public String motif;
  public String auteur;
  public LocalDateTime horodatage;
  public String reference;
}
