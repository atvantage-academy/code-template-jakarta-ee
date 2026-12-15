package de.schulung.tickets.shared.idempotency;

import java.util.function.Supplier;

/**
 * What the IdempotencyInterceptor needs to run a call only
 * once - without knowing how the keys are stored. This
 * package defines the interface; the persistence implements
 * it (JpaIdempotentExecution - dependency inversion, as with
 * TicketSink).
 * <p>
 * One method, not find and save: the action and the key must
 * be committed together. Between a find and a save, a
 * crash would leave a ticket without its key - and a
 * repetition would create it twice.
 */
public interface IdempotentExecution {

  /**
   * Runs the action once per operation and key and records
   * its result.
   *
   * @param operation   the operation the key belongs to
   * @param key         the idempotency key
   * @param fingerprint identifies the arguments of the call
   * @param action      runs the call and returns its result
   *                    as text - or null if it must not be
   *                    recorded (say, an error response)
   * @return the result of the action, or the recorded one
   * for a key that is already known
   * @throws IdempotencyKeyException if the key belongs to
   *                                 another call or is in use
   */
  String executeOnce(
      String operation,
      String key,
      String fingerprint,
      Supplier<String> action
  );

}
