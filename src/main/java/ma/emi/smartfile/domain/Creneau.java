package ma.emi.smartfile.domain;
import jakarta.persistence.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
@Entity @Table(name = "creneaux")
public class Creneau {
  static final DateTimeFormatter H = DateTimeFormatter.ofPattern("HH'h'mm");
  @Id public String id;
  public LocalDate jour;
  public LocalTime heureDebut;
  public int dureeMin;
  public int capacite;
  public int nbReservations;
  public int getPlaces() { return capacite - nbReservations; }
  public String getNiveau() {
    if (nbReservations >= capacite) return "COMPLET";
    return nbReservations * 100 >= capacite * 70 ? "PRESQUE" : "DISPONIBLE";
  }
  public int getTaux() { return capacite == 0 ? 0 : nbReservations * 100 / capacite; }
  public String getLibelle() { return H.format(heureDebut) + "–" + H.format(heureDebut.plusMinutes(dureeMin)); }
  public String getDebutLibelle() { return H.format(heureDebut); }
}
