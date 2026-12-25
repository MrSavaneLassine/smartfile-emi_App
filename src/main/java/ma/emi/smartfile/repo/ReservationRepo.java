package ma.emi.smartfile.repo;
import java.time.*;
import java.util.*;
import ma.emi.smartfile.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface ReservationRepo extends JpaRepository<Reservation, Long> {
  Optional<Reservation> findByJeton(String jeton);
  Optional<Reservation> findFirstByMatriculeAndJourOrderByCreeLeDesc(String matricule, LocalDate jour);
  List<Reservation> findByMatriculeAndJourGreaterThanEqualAndStatutNotOrderByJourAsc(String m, LocalDate j, Statut s);
  List<Reservation> findByJourAndStatutNotOrderByCreneauId(LocalDate jour, Statut s);
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("update Reservation r set r.statut = ma.emi.smartfile.domain.Statut.UTILISEE, r.passeLe = :now, r.agent = :agent "
       + "where r.id = :id and r.statut = ma.emi.smartfile.domain.Statut.VALIDE")
  int marquerUtilisee(@Param("id") Long id, @Param("now") LocalDateTime now, @Param("agent") String agent);
  @Query("select r.creneauId, count(r) from Reservation r where r.jour = :jour "
       + "and r.statut = ma.emi.smartfile.domain.Statut.UTILISEE group by r.creneauId")
  List<Object[]> passagesParCreneau(@Param("jour") LocalDate jour);
}
