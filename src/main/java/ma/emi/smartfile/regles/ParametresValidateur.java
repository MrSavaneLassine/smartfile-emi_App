package ma.emi.smartfile.regles;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
/** EF-16 : bornes de validité des paramètres. */
public final class ParametresValidateur {
  private ParametresValidateur() {}
  public static List<String> valider(LocalTime ouv, LocalTime fer, int duree, int cap, int joursAvant, int tol, String domaine) {
    List<String> e = new ArrayList<>();
    if (ouv.isBefore(LocalTime.of(8, 0)) || ouv.isAfter(LocalTime.of(16, 0))) e.add("Heure d’ouverture : entre 08h00 et 16h00.");
    if (fer.isBefore(LocalTime.of(9, 0)) || fer.isAfter(LocalTime.of(18, 0))) e.add("Heure de fermeture : entre 09h00 et 18h00.");
    if (!ouv.isBefore(fer)) e.add("L’ouverture doit précéder la fermeture.");
    if (duree < 5 || duree > 60) e.add("Durée d’un créneau : entre 5 et 60 minutes.");
    else if (ouv.isBefore(fer) && ChronoUnit.MINUTES.between(ouv, fer) % duree != 0)
      e.add("La durée d’ouverture doit être un multiple de la durée d’un créneau.");
    if (cap < 1 || cap > 500) e.add("Capacité : entre 1 et 500.");
    if (joursAvant < 0 || joursAvant > 7) e.add("Heure limite : jusqu’à 7 jours avant.");
    if (tol < 0 || tol > 15) e.add("Tolérance : entre 0 et 15 minutes.");
    if (domaine == null || domaine.isBlank()) e.add("Indiquez au moins un domaine institutionnel.");
    return e;
  }
}
