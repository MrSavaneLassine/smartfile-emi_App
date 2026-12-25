package ma.emi.smartfile.config;
import java.time.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class AppConfig {
  /** Horloge unique du serveur (fuseau du restaurant) : jamais l'horloge du client. */
  @Bean Clock clock(@Value("${app.timezone}") String tz) { return Clock.system(ZoneId.of(tz)); }
  @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); } // ENF-10
}
