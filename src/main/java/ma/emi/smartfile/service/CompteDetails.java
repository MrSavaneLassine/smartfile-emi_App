package ma.emi.smartfile.service;
import java.time.*;
import ma.emi.smartfile.repo.UtilisateurRepo;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service
public class CompteDetails implements UserDetailsService {
  private final UtilisateurRepo users; private final Clock clock;
  public CompteDetails(UtilisateurRepo u, Clock c) { users = u; clock = c; }
  @Override public UserDetails loadUserByUsername(String email) {
    var u = users.findByEmailIgnoreCase(email).orElseThrow(() -> new UsernameNotFoundException("?"));
    boolean verrouille = u.verrouJusqua != null && u.verrouJusqua.isAfter(LocalDateTime.now(clock));
    return User.withUsername(u.email).password(u.motDePasseHash).roles(u.role.name()).accountLocked(verrouille).build();
  }
}
