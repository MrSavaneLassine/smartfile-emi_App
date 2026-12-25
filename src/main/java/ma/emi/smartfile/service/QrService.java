package ma.emi.smartfile.service;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import java.io.ByteArrayOutputStream;
import java.util.*;
import org.springframework.stereotype.Service;
/** EF-10 : QR de 300 px avec zone de silence ; le contenu est uniquement le jeton aléatoire (ENF-12). */
@Service
public class QrService {
  public String dataUri(String jeton) {
    try {
      BitMatrix m = new MultiFormatWriter().encode(jeton, BarcodeFormat.QR_CODE, 300, 300, Map.of(EncodeHintType.MARGIN, 4));
      ByteArrayOutputStream o = new ByteArrayOutputStream();
      MatrixToImageWriter.writeToStream(m, "PNG", o);
      return "data:image/png;base64," + Base64.getEncoder().encodeToString(o.toByteArray());
    } catch (Exception e) { throw new IllegalStateException(e); }
  }
  public byte[] png(String jeton) {
  return java.util.Base64.getDecoder().decode(dataUri(jeton).substring("data:image/png;base64,".length()));
  }
}
