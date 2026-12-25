package ma.emi.smartfile.domain;
import jakarta.persistence.*;
import java.time.LocalTime;
@Entity @Table(name = "parametres")
public class Parametres {
  @Id public Integer id = 1;
  public LocalTime heureOuverture;
  public LocalTime heureFermeture;
  public int dureeCreneau;
  public int capaciteDefaut;
  public LocalTime heureLimite;
  public int joursAvantLimite;
  public int tolerance;
  public String domaine;
}
