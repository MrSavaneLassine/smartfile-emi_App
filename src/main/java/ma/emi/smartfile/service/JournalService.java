package ma.emi.smartfile.service;
import java.time.*;
import ma.emi.smartfile.domain.JournalControle;
import ma.emi.smartfile.repo.JournalRepo;
import org.springframework.stereotype.Service;
/** ENF-16 : écriture seule. Chaque contrôle, changement de paramètre/rôle et export est journalisé. */
@Service
public class JournalService {
  private final JournalRepo repo; private final Clock clock;
  public JournalService(JournalRepo r, Clock c) { repo = r; clock = c; }
  public void log(String type, String resultat, String motif, String auteur, String ref) {
    JournalControle j = new JournalControle();
    j.typeEvenement = type; j.resultat = resultat; j.motif = motif; j.auteur = auteur;
    j.reference = ref == null ? null : (ref.length() > 8 && type.startsWith("S") ? ref.substring(0, 8) : ref); // codes inconnus tronqués à 8 car.
    j.horodatage = LocalDateTime.now(clock);
    repo.save(j);
  }
}
