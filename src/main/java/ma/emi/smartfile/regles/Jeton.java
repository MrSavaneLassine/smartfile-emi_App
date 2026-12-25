package ma.emi.smartfile.regles;
import java.security.SecureRandom;
import java.util.Base64;
/** ENF-12 : 128 bits d'aléa cryptographique, base64url, 22 caractères. */
public final class Jeton {
  private static final SecureRandom R = new SecureRandom();
  private Jeton() {}
  public static String generer() { return token(16); }
  public static String token(int octets) {
    byte[] b = new byte[octets]; R.nextBytes(b);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
  }
}
