package de.schulung.tickets.persistence;

import de.schulung.tickets.shared.idempotency.IdempotencyKeyException;
import de.schulung.tickets.shared.idempotency.IdempotentExecution;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

import static de.schulung.tickets.shared.idempotency.IdempotencyKeyException.Reason.IN_USE;
import static de.schulung.tickets.shared.idempotency.IdempotencyKeyException.Reason.REUSED;

/**
 * Implements the port of shared.idempotency with Jakarta
 * Persistence - as DataTicketSink implements the TicketSink of
 * the domain. The persistence may depend on shared: every
 * layer may. The other way round not: shared is used by every
 * layer, so it must not depend on the persistence - that is
 * why this class is here and not next to the port.
 * <p>
 * It also opens the transaction: the action (creating the
 * ticket) and the record of its key are committed together
 * or not at all. The TicketService joins it (REQUIRED).
 */
@ApplicationScoped
@Typed(IdempotentExecution.class)
public class JpaIdempotentExecution
    implements IdempotentExecution {

  @Inject
  IdempotencyRecords records;

  @Override
  @Transactional
  public String executeOnce(
      String operation,
      String key,
      String fingerprint,
      Supplier<String> action
  ) {
    Optional<IdempotencyRecordEntity> known =
        records.find(operation, key);
    if (known.isPresent()) {
      return replay(known.get(), key, fingerprint);
    }
    String result = action.get();
    // null: the result must not be recorded (say, an error
    // response) - the caller may repeat with the same key.
    if (result != null
        && !records.insert(
            toEntity(operation, key, fingerprint, result))) {
      // An exception rolls back the transaction - and with
      // it the ticket that the action has just created.
      throw new IdempotencyKeyException(IN_USE, key);
    }
    return result;
  }

  private static String replay(
      IdempotencyRecordEntity record,
      String key,
      String fingerprint
  ) {
    if (!record.getFingerprint().equals(fingerprint)) {
      throw new IdempotencyKeyException(REUSED, key);
    }
    return record.getResult();
  }

  private static IdempotencyRecordEntity toEntity(
      String operation,
      String key,
      String fingerprint,
      String result
  ) {
    IdempotencyRecordEntity record =
        new IdempotencyRecordEntity();
    record.setOperation(operation);
    record.setKey(key);
    record.setFingerprint(fingerprint);
    record.setResult(result);
    record.setCreatedAt(LocalDateTime.now());
    return record;
  }

}
