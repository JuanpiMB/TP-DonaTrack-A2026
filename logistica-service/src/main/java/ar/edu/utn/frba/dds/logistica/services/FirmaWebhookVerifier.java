package ar.edu.utn.frba.dds.logistica.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class FirmaWebhookVerifier {

  private static final String ALGORITMO = "HmacSHA256";
  private static final String PREFIJO = "sha256=";

  public boolean esValida(String payload, String firmaRecibida, String clientSecret) {
    if (payload == null || firmaRecibida == null || clientSecret == null) {
      return false;
    }
    String firmaEsperada = firmaHeader(payload, clientSecret);
    return MessageDigest.isEqual(
        firmaEsperada.getBytes(StandardCharsets.UTF_8),
        firmaRecibida.getBytes(StandardCharsets.UTF_8));
  }

  public String firmaHeader(String payload, String clientSecret) {
    return PREFIJO + calcularFirma(payload, clientSecret);
  }

  public String calcularFirma(String payload, String clientSecret) {
    try {
      Mac mac = Mac.getInstance(ALGORITMO);
      mac.init(new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), ALGORITMO));
      byte[] hmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
      return aHexadecimal(hmac);
    } catch (Exception e) {
      throw new IllegalStateException("No se pudo calcular la firma HMAC del webhook", e);
    }
  }

  private String aHexadecimal(byte[] bytes) {
    StringBuilder hex = new StringBuilder(bytes.length * 2);
    for (byte b : bytes) {
      hex.append(String.format("%02x", b));
    }
    return hex.toString();
  }
}
