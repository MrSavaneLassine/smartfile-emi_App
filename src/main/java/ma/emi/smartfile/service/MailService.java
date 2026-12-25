package ma.emi.smartfile.service;
import org.slf4j.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
/** Envoie un e-mail si spring.mail.host est configuré ; sinon affiche le lien dans la console (développement). */
@Service
public class MailService {
  private static final Logger LOG = LoggerFactory.getLogger(MailService.class);
  private final ObjectProvider<JavaMailSender> sender;
  public MailService(ObjectProvider<JavaMailSender> s) { sender = s; }
  public void envoyer(String a, String sujet, String texte) {
    JavaMailSender s = sender.getIfAvailable();
    if (s == null) { LOG.info("\n=== E-MAIL (non envoyé, mode dev) ===\nÀ : {}\nObjet : {}\n{}\n====================================", a, sujet, texte); return; }
    SimpleMailMessage m = new SimpleMailMessage(); m.setTo(a); m.setSubject(sujet); m.setText(texte); s.send(m);
  }
}
