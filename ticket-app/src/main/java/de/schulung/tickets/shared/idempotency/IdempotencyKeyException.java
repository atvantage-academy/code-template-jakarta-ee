package de.schulung.tickets.shared.idempotency;

/**
 * A call whose idempotency key is missing or cannot be used.
 * Only the reason, no status code: what that means for a
 * client, decides the layer that has one - the REST boundary
 * maps the reason to 400, 422 or 409
 * (IdempotencyKeyExceptionMapper).
 */
public class IdempotencyKeyException
    extends RuntimeException {

  public enum Reason {
    // The call carries no key, but needs one.
    MISSING,
    // The key was used for a call with other arguments.
    REUSED,
    // A call with the same key is running right now.
    IN_USE
  }

  private final Reason reason;

  public IdempotencyKeyException(
      Reason reason,
      String key
  ) {
    super(message(reason, key));
    this.reason = reason;
  }

  private static String message(Reason reason, String key) {
    return switch (reason) {
      case MISSING -> "An idempotency key is required";
      case REUSED -> ("Idempotency key %s was used for"
          + " another request").formatted(key);
      case IN_USE -> ("A request with idempotency key %s"
          + " is in progress").formatted(key);
    };
  }

  public Reason getReason() {
    return reason;
  }

}
