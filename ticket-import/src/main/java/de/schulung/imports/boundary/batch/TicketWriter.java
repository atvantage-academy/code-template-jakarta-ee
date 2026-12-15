package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.Ticket;
import de.schulung.imports.domain.TicketMigration;
import de.schulung.imports.domain.TicketRejectedException;
import jakarta.batch.api.chunk.AbstractItemWriter;
import jakarta.batch.runtime.context.StepContext;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;
import java.util.TreeSet;
import java.util.logging.Logger;

/**
 * Hands the tickets of a chunk to the target, one by one.
 * <p>
 * A ticket that the target rejects does not stop the
 * others. A skippable exception would not do: in the
 * writer, it skips the whole chunk. So the writer notes
 * the legacy number in the persistent user data of the
 * step - the job repository stores it with the checkpoint,
 * and a set counts a ticket only once, even when its
 * chunk is written again.
 */
@Named
@Dependent
public class TicketWriter extends AbstractItemWriter {

  private static final Logger LOG =
      Logger.getLogger(TicketWriter.class.getName());

  @Inject
  TicketMigration migration;

  @Inject
  StepContext step;

  @Override
  public void writeItems(List<Object> items) {
    for (Object item : items) {
      Ticket ticket = (Ticket) item;
      try {
        migration.transfer(ticket);
      } catch (TicketRejectedException e) {
        LOG.warning(() -> "Rejected: " + e.getMessage());
        reject(ticket.legacyId());
      }
    }
  }

  // Set it again after every change: an implementation
  // may copy the data when it is set
  @SuppressWarnings("unchecked")
  private void reject(String legacyId) {
    TreeSet<String> rejected =
        step.getPersistentUserData() == null
            ? new TreeSet<>()
            : new TreeSet<>((TreeSet<String>)
                step.getPersistentUserData());
    rejected.add(legacyId);
    step.setPersistentUserData(rejected);
  }
}
