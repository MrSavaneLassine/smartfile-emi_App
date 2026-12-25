package ma.emi.smartfile.domain;
import jakarta.persistence.*;
@Entity @Table(name = "verrous")
public class Verrou {
  @Id public String id;
  public Long reservationId;
}
