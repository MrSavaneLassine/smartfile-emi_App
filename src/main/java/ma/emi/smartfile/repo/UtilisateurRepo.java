package ma.emi.smartfile.repo;
import java.util.Optional;
import ma.emi.smartfile.domain.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UtilisateurRepo extends JpaRepository<Utilisateur, Long> {
  Optional<Utilisateur> findByEmailIgnoreCase(String email);
  Optional<Utilisateur> findByMatricule(String matricule);
  Optional<Utilisateur> findByVerifToken(String t);
  Optional<Utilisateur> findByResetToken(String t);
  boolean existsByMatricule(String m);
  boolean existsByEmailIgnoreCase(String e);
}
