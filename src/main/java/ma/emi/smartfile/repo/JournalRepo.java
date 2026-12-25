package ma.emi.smartfile.repo;
import java.time.LocalDateTime;
import java.util.List;
import ma.emi.smartfile.domain.JournalControle;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface JournalRepo extends JpaRepository<JournalControle, Long> {
  long countByTypeEvenementAndResultatAndHorodatageBetween(String type, String resultat, LocalDateTime a, LocalDateTime b);
  @Query("select j.motif, count(j) from JournalControle j where j.typeEvenement in ('SCAN','MATRICULE') and j.resultat = 'REFUSE' "
       + "and j.horodatage >= :a and j.horodatage < :b group by j.motif order by count(j) desc")
  List<Object[]> refusParMotif(@Param("a") LocalDateTime a, @Param("b") LocalDateTime b);
}
