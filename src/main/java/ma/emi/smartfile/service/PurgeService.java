package ma.emi.smartfile.service;
import java.time.*;
import org.slf4j.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** ENF-15 (loi 09-08) : conservation limitée à 90 jours. Exécutée chaque nuit à 3h ; chaque exécution est consignée. */
@Service
public class PurgeService {
  private static final Logger LOG = LoggerFactory.getLogger(PurgeService.class);
  private final JdbcTemplate jdbc; private final Clock clock;
  public PurgeService(JdbcTemplate j, Clock c) { jdbc = j; clock = c; }
  @Scheduled(cron = "0 0 3 * * *") @Transactional
  public void purger() {
    LocalDate limite = LocalDate.now(clock).minusDays(90);
    jdbc.update("delete from verrous where reservation_id in (select id from reservations where jour < ?)", limite);
    int r = jdbc.update("delete from reservations where jour < ?", limite);
    int j = jdbc.update("delete from journal where horodatage < ?", limite.atStartOfDay());
    int c = jdbc.update("delete from creneaux where jour < ?", limite);
    LOG.info("Purge 90 jours : {} réservations, {} entrées de journal, {} créneaux supprimés", r, j, c);
  }
}
