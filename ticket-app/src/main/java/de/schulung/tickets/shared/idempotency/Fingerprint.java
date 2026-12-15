package de.schulung.tickets.shared.idempotency;

import jakarta.interceptor.InvocationContext;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Parameter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/**
 * The fingerprint of a call: the SHA-256 hash of the JSON of
 * its arguments. With it, the interceptor recognizes whether
 * a repetition carries the same data as the first call.
 * <p>
 * Not hashCode(): the hash code of an enum (Status,
 * Priority) is its identity and changes with every restart
 * of the server - the same call would no longer match. JSON-B
 * writes the properties in a fixed order, so equal data
 * gives equal JSON.
 * <p>
 * Public only for the annotation {@link Ignore}; the methods
 * are for the IdempotencyInterceptor in this package.
 */
public final class Fingerprint {

  /**
   * Leaves a parameter of an @Idempotent method out of its
   * fingerprint. By default, all parameters make up the
   * fingerprint. Mark only what is no data of the call, such
   * as the UriInfo of a resource method:
   * <pre>
   * &#64;Idempotent(operation = "create-ticket")
   * public Response createTicket(
   *     TicketDto ticket,
   *     &#64;Fingerprint.Ignore &#64;Context UriInfo uriInfo) {
   *   ...
   * }
   * </pre>
   * An exception, not a list of what counts: a parameter
   * added later counts by itself. Forgetting to list it would
   * let a repetition with other data pass as the same call.
   */
  @Target(ElementType.PARAMETER)
  @Retention(RetentionPolicy.RUNTIME)
  public @interface Ignore {
  }

  // Created on first use, not when the class is loaded: the
  // unit test of arguments() needs no implementation of
  // JSON-B.
  private static final class Json {
    static final Jsonb JSONB = JsonbBuilder.create();
  }

  private Fingerprint() {
  }

  // The fingerprint of the intercepted call.
  static String of(InvocationContext context) {
    return sha256(Json.JSONB.toJson(arguments(context)));
  }

  // The arguments that make up the fingerprint: all, except
  // those whose parameter carries @Fingerprint.Ignore.
  static Object[] arguments(InvocationContext context) {
    Parameter[] parameters = context.getMethod().getParameters();
    Object[] arguments = context.getParameters();
    List<Object> counted = new ArrayList<>();
    for (int i = 0; i < parameters.length; i++) {
      if (!parameters[i].isAnnotationPresent(Ignore.class)) {
        counted.add(arguments[i]);
      }
    }
    return counted.toArray();
  }

  private static String sha256(String text) {
    try {
      byte[] hash = MessageDigest
          .getInstance("SHA-256")
          .digest(text.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      // Every Java runtime has to support SHA-256.
      throw new IllegalStateException(e);
    }
  }

}
