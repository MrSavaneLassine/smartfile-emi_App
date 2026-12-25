package ma.emi.smartfile;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import ma.emi.smartfile.regles.*;
import org.junit.jupiter.api.Test;
class ReglesTest {
  static final ZoneId Z = ZoneId.of("Africa/Casablanca");
  static final LocalDate JOUR = LocalDate.of(2026, 12, 24);   // limite : 23/12 à 11h30
  static Instant at(int h, int m, int s) { return LocalDate.of(2026, 12, 23).atTime(h, m, s).atZone(Z).toInstant(); }
  @Test void limiteUneSecondeAvant() { assertFalse(HeureLimite.depassee(at(11, 29, 59), JOUR, LocalTime.of(11, 30), 1, Z)); }
  @Test void limiteExacte() { assertFalse(HeureLimite.depassee(at(11, 30, 0), JOUR, LocalTime.of(11, 30), 1, Z)); }
  @Test void limiteUneSecondeApres() { assertTrue(HeureLimite.depassee(at(11, 30, 1), JOUR, LocalTime.of(11, 30), 1, Z)); }
  @Test void jetonFait22Caracteres() { assertEquals(22, Jeton.generer().length()); assertNotEquals(Jeton.generer(), Jeton.generer()); }
  @Test void parametresParDefautValides() { assertTrue(ParametresValidateur.valider(LocalTime.of(11, 30), LocalTime.of(13, 30), 15, 125, 1, 5, "student.emi.ac.ma").isEmpty()); }
  @Test void dureeNonDiviseurRefusee() { assertFalse(ParametresValidateur.valider(LocalTime.of(11, 30), LocalTime.of(13, 30), 25, 125, 1, 5, "student.emi.ac.ma").isEmpty()); }
  @Test void capaciteHorsBorne() { assertFalse(ParametresValidateur.valider(LocalTime.of(11, 30), LocalTime.of(13, 30), 15, 501, 1, 5, "student.emi.ac.ma").isEmpty()); }
}
