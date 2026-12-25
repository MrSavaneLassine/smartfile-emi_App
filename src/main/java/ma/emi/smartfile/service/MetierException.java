package ma.emi.smartfile.service;
public class MetierException extends RuntimeException {
  public final String code;
  public MetierException(String code, String message) { super(message); this.code = code; }
}
