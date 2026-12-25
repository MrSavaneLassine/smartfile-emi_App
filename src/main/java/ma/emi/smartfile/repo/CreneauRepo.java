package ma.emi.smartfile.repo;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.*;
import ma.emi.smartfile.domain.Creneau;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface CreneauRepo extends JpaRepository<Creneau, String> {
  List<Creneau> findByJourOrderByHeureDebut(LocalDate jour);
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select c from Creneau c where c.id = :id")
  Optional<Creneau> verrouiller(@Param("id") String id);
}
