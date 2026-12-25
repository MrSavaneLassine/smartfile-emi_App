package ma.emi.smartfile;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import ma.emi.smartfile.domain.Statut;
import ma.emi.smartfile.regles.ValidationAcces;
import ma.emi.smartfile.regles.ValidationAcces.*;
import org.junit.jupiter.api.Test;
/** Jeu de tests minimal de la section 4.3 du CDC (CR-07) : créneau 12h00–12h15, tolérance 5 min. */
class ValidationAccesTest {
  static final LocalDate J = LocalDate.of(2026, 12, 24);
  static Ticket t(Statut s, LocalDateTime passe) { return new Ticket(J, s, J.atTime(12, 0), 15, passe); }
  static LocalDateTime h(int h, int m) { return J.atTime(h, m); }
  @Test void borneBasseRefusee() { assertFalse(ValidationAcces.valider(t(Statut.VALIDE, null), h(11, 54), 5).accepte()); }
  @Test void borneBasseIncluse() { assertTrue(ValidationAcces.valider(t(Statut.VALIDE, null), h(11, 55), 5).accepte()); }
  @Test void borneHauteIncluse() { assertTrue(ValidationAcces.valider(t(Statut.VALIDE, null), h(12, 20), 5).accepte()); }
  @Test void borneHauteRefusee() {
    var r = ValidationAcces.valider(t(Statut.VALIDE, null), h(12, 21), 5);
    assertFalse(r.accepte()); assertEquals("Hors créneau ; votre créneau : 12h00", r.motif());
  }
  @Test void ticketDejaUtilisePrioritaireSurHorsCreneau() {
    var r = ValidationAcces.valider(t(Statut.UTILISEE, h(12, 2)), h(12, 40), 5);
    assertEquals("Ticket déjà utilisé à 12h02", r.motif());
  }
  @Test void reservationAnnulee() { assertEquals("Réservation annulée", ValidationAcces.valider(t(Statut.ANNULEE, null), h(12, 0), 5).motif()); }
  @Test void autreJour() { assertEquals("Réservation non valable aujourd’hui", ValidationAcces.valider(t(Statut.VALIDE, null), h(12, 0).plusDays(1), 5).motif()); }
  @Test void inconnue() { assertEquals("Réservation inconnue", ValidationAcces.valider(null, h(12, 0), 5).motif()); }
}
