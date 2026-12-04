package de.schulung.tickets;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

/**
 * Creates signed JWTs for tests - with the JDK only, no library. In production an identity
 * provider (e.g. Keycloak) issues them; the ticket app only checks them with the public key.
 * <p>
 * The private key in src/test/resources is a training key. It exists only for tests and
 * exercises - a real private key never belongs in a repository.
 * <p>
 * Run main to print tokens for curl (valid until 2100):
 * {@code java src/test/java/de/schulung/tickets/JwtTokens.java}
 */
public final class JwtTokens {

  public static final String ISSUER = "https://academy.example/tickets";
  private static final long VALID_UNTIL = Instant.parse("2100-01-01T00:00:00Z").getEpochSecond();

  private JwtTokens() {
  }

  public static String token(String user, String... groups) {
    String header = """
        {"alg":"RS256","typ":"JWT"}""";
    String payload = """
        {"iss":"%s","upn":"%s","sub":"%s","groups":[%s],"iat":%d,"exp":%d}""".formatted(
        ISSUER, user, user, quoted(groups), Instant.now().getEpochSecond(), VALID_UNTIL);
    String unsigned = base64(header.getBytes(StandardCharsets.UTF_8))
        + "." + base64(payload.getBytes(StandardCharsets.UTF_8));
    try {
      Signature signature = Signature.getInstance("SHA256withRSA");
      signature.initSign(privateKey());
      signature.update(unsigned.getBytes(StandardCharsets.US_ASCII));
      return unsigned + "." + base64(signature.sign());
    } catch (GeneralSecurityException | IOException e) {
      throw new IllegalStateException("Cannot sign token", e);
    }
  }

  private static String quoted(String... values) {
    return String.join(",", Arrays.stream(values).map(v -> "\"" + v + "\"").toList());
  }

  private static String base64(byte[] bytes) {
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private static PrivateKey privateKey() throws IOException, GeneralSecurityException {
    String pem;
    try (InputStream in = JwtTokens.class.getResourceAsStream("/privateKey.pem")) {
      pem = in != null
          ? new String(in.readAllBytes(), StandardCharsets.US_ASCII)
          : Files.readString(Path.of("src/test/resources/privateKey.pem"));
    }
    String base64 = pem.replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", "");
    return KeyFactory.getInstance("RSA")
        .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64)));
  }

  public static void main(String[] args) {
    System.out.println("agent (alice):  " + token("alice", "agent"));
    System.out.println("viewer (bob):   " + token("bob", "viewer"));
  }
}
