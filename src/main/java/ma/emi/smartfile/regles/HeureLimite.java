package ma.emi.smartfile.regles;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
/** EF-07 : heure limite d'un jour J = (J - joursAvant) à l'heure paramétrée, fuseau du restaurant. */
public final class HeureLimite {
  private HeureLimite() {}
  public static ZonedDateTime pour(LocalDate jour, LocalTime heure, int joursAvant, ZoneId zone) {
    return jour.minusDays(joursAvant).atTime(heure).atZone(zone);
  }
  public static boolean depassee(Instant maintenant, LocalDate jour, LocalTime heure, int joursAvant, ZoneId zone) {
    return maintenant.isAfter(pour(jour, heure, joursAvant, zone).toInstant());
  }
  public static String libelle(LocalDate jour, LocalTime heure, int joursAvant, ZoneId zone) {
    return pour(jour, heure, joursAvant, zone).format(DateTimeFormatter.ofPattern("EEEE d MMMM 'à' HH'h'mm", Locale.FRENCH));
  }
}
