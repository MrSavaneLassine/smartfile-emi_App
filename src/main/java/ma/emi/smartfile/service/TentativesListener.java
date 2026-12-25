package ma.emi.smartfile.service;
import java.time.*;
import ma.emi.smartfile.repo.UtilisateurRepo;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
/** EF-01 : verrouillage temporaire de 10 minutes après 5 échecs consécutifs. */
@Component
public class TentativesListener {
  private final UtilisateurRepo users; private final Clock clock;
  public TentativesListener(UtilisateurRepo u, Clock c) { users = u; clock = c; }
  @EventListener @Transactional
  public void echec(AuthenticationFailureBadCredentialsEvent e) {
    users.findByEmailIgnoreCase(e.getAuthentication().getName()).ifPresent(u -> {
      if (++u.tentativesEchec >= 5) { u.verrouJusqua = LocalDateTime.now(clock).plusMinutes(10); u.tentativesEchec = 0; }
    });
  }
  @EventListener @Transactional
  public void succes(AuthenticationSuccessEvent e) {
    users.findByEmailIgnoreCase(e.getAuthentication().getName()).ifPresent(u -> { u.tentativesEchec = 0; u.verrouJusqua = null; });
  }
}
