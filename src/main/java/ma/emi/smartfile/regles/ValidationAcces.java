package ma.emi.smartfile.regles;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import ma.emi.smartfile.domain.Statut;
/** Section 4.3 du CDC : les 5 contrôles dans l'ordre normatif. Fonction pure (ENF-01). */
public final class ValidationAcces {
  private ValidationAcces() {}
  static final DateTimeFormatter H = DateTimeFormatter.ofPattern("HH'h'mm");
  public record Ticket(LocalDate jour, Statut statut, LocalDateTime debutCreneau, int dureeMin, LocalDateTime passeLe) {}
  public record Resultat(boolean accepte, String motif) {}

  public static Resultat valider(Ticket t, LocalDateTime maintenant, int toleranceMin) {
    if (t == null) return new Resultat(false, "Réservation inconnue");
    if (!t.jour().equals(maintenant.toLocalDate())) return new Resultat(false, "Réservation non valable aujourd’hui");
    if (t.statut() == Statut.ANNULEE) return new Resultat(false, "Réservation annulée");
    if (t.statut() == Statut.UTILISEE)
      return new Resultat(false, "Ticket déjà utilisé à " + (t.passeLe() == null ? "?" : H.format(t.passeLe())));
    LocalDateTime h = maintenant.truncatedTo(ChronoUnit.MINUTES);
    LocalDateTime debut = t.debutCreneau().minusMinutes(toleranceMin);
    LocalDateTime fin = t.debutCreneau().plusMinutes(t.dureeMin() + toleranceMin);
    if (h.isBefore(debut) || h.isAfter(fin))
      return new Resultat(false, "Hors créneau ; votre créneau : " + H.format(t.debutCreneau()));
    return new Resultat(true, "Accès autorisé");
  }
}
