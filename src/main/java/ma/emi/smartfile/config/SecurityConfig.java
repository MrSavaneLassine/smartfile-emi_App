package ma.emi.smartfile.config;
import jakarta.servlet.http.*;
import java.io.IOException;
import ma.emi.smartfile.service.CompteDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.*;
import org.springframework.security.web.SecurityFilterChain;
@Configuration @EnableWebSecurity
public class SecurityConfig {
  @Bean SecurityFilterChain chain(HttpSecurity http, CompteDetails uds, @Value("${app.remember-key}") String key) throws Exception {
    http.authorizeHttpRequests(a -> a   // moindre privilège : tout est interdit sauf ce qui est ouvert
        .requestMatchers("/login", "/inscription", "/verifier", "/mot-de-passe/**", "/css/**", "/js/**", "/sw.js", "/actuator/health", "/error").permitAll()
        .requestMatchers("/scanner/**", "/api/controle/**").hasAnyRole("AGENT", "ADMIN")
        .requestMatchers("/admin/**").hasRole("ADMIN")
        .requestMatchers(HttpMethod.POST, "/reservations/**").hasRole("ETUDIANT")
        .requestMatchers("/ticket", "/creneaux", "/recapitulatif").hasRole("ETUDIANT")
        .anyRequest().authenticated())
      .formLogin(f -> f.loginPage("/login").successHandler(this::apresConnexion).failureHandler(this::echec).permitAll())
      .rememberMe(r -> r.key(key).userDetailsService(uds).tokenValiditySeconds(7 * 24 * 3600))
      .logout(l -> l.logoutSuccessUrl("/login?logout"));
    return http.build();
  }
  private void apresConnexion(HttpServletRequest rq, HttpServletResponse rs, Authentication a) throws IOException {
    boolean admin = a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    boolean agent = a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_AGENT"));
    rs.sendRedirect(rq.getContextPath() + (admin ? "/admin" : agent ? "/scanner" : "/"));
  }
  private void echec(HttpServletRequest rq, HttpServletResponse rs, AuthenticationException e) throws IOException {
    rs.sendRedirect(rq.getContextPath() + (e instanceof LockedException ? "/login?locked" : "/login?error"));
  }
}
