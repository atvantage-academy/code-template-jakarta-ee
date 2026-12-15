package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.Ticket;
import de.schulung.imports.domain.TicketMigration;
import de.schulung.imports.domain.TicketRejectedException;
import jakarta.batch.runtime.context.StepContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketWriterTest {

  @Mock
  TicketMigration migration;
  @Mock
  StepContext step;
  @InjectMocks
  TicketWriter writer;

  private final Ticket first =
      new Ticket("ALT-1", "Eins", null, null, null);
  private final Ticket rejected =
      new Ticket("ALT-2", "Zwei", null, null, null);
  private final Ticket third =
      new Ticket("ALT-3", "Drei", null, null, null);

  @Test
  void writesTheOthersIfOneIsRejected() {
    // The step context keeps what the writer puts in
    Serializable[] data = new Serializable[1];
    doAnswer(call -> data[0] = call.getArgument(0))
        .when(step).setPersistentUserData(any());
    when(step.getPersistentUserData())
        .thenAnswer(call -> data[0]);
    // lenient: the other tickets are transferred as well
    lenient().doThrow(new TicketRejectedException("ALT-2", "no"))
        .when(migration).transfer(rejected);

    writer.writeItems(List.of(first, rejected, third));
    // The same chunk again, as after a restart
    writer.writeItems(List.of(rejected));

    verify(migration).transfer(first);
    verify(migration).transfer(third);
    assertThat(data[0]).isEqualTo(Set.of("ALT-2"));
  }
}
