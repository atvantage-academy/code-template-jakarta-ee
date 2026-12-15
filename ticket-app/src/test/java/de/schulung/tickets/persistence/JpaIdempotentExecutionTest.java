package de.schulung.tickets.persistence;

import de.schulung.tickets.shared.idempotency.IdempotencyKeyException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static de.schulung.tickets.shared.idempotency.IdempotencyKeyException.Reason.IN_USE;
import static de.schulung.tickets.shared.idempotency.IdempotencyKeyException.Reason.REUSED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The decisions of the adapter, without server and
 * database: IdempotencyRecords is a mock. Whether action and
 * key are really committed together, only the integration
 * test against the server shows (IdempotencyIT).
 */
@ExtendWith(MockitoExtension.class)
class JpaIdempotentExecutionTest {

  private static final String RESULT =
      "{\"status\":201,\"location\":\"/api/tickets/1\"}";

  @Mock
  IdempotencyRecords records;

  @InjectMocks
  JpaIdempotentExecution adapter;

  // Counts how often the action runs.
  private final AtomicInteger calls = new AtomicInteger();

  private Supplier<String> action(String result) {
    return () -> {
      calls.incrementAndGet();
      return result;
    };
  }

  private static IdempotencyRecordEntity known(
      String fingerprint
  ) {
    IdempotencyRecordEntity record =
        new IdempotencyRecordEntity();
    record.setOperation("op");
    record.setKey("k1");
    record.setFingerprint(fingerprint);
    record.setResult(RESULT);
    return record;
  }

  @Test
  void newKeyRunsActionAndRecordsIt() {
    when(records.find("op", "k1")).thenReturn(Optional.empty());
    when(records.insert(any())).thenReturn(true);

    String result = adapter
        .executeOnce("op", "k1", "f1", action(RESULT));

    assertThat(result).isEqualTo(RESULT);
    assertThat(calls).hasValue(1);
    verify(records).insert(any());
  }

  @Test
  void knownKeyWithSameDataReturnsRecordedResult() {
    when(records.find("op", "k1"))
        .thenReturn(Optional.of(known("f1")));

    String result = adapter
        .executeOnce("op", "k1", "f1", action(RESULT));

    assertThat(result).isEqualTo(RESULT);
    assertThat(calls).hasValue(0);
    verify(records, never()).insert(any());
  }

  @Test
  void knownKeyWithOtherDataIsRejected() {
    when(records.find("op", "k1"))
        .thenReturn(Optional.of(known("f1")));

    assertThatThrownBy(() -> adapter
        .executeOnce("op", "k1", "f2", action(RESULT)))
        .isInstanceOf(IdempotencyKeyException.class)
        .extracting("reason")
        .isEqualTo(REUSED);
    assertThat(calls).hasValue(0);
  }

  @Test
  void keyInsertedMeanwhileIsInUse() {
    when(records.find("op", "k1")).thenReturn(Optional.empty());
    when(records.insert(any())).thenReturn(false);

    assertThatThrownBy(() -> adapter
        .executeOnce("op", "k1", "f1", action(RESULT)))
        .isInstanceOf(IdempotencyKeyException.class)
        .extracting("reason")
        .isEqualTo(IN_USE);
  }

  @Test
  void resultNotToBeRecordedIsNotRecorded() {
    when(records.find("op", "k1")).thenReturn(Optional.empty());

    String result = adapter
        .executeOnce("op", "k1", "f1", action(null));

    assertThat(result).isNull();
    verify(records, never()).insert(any());
  }

}
