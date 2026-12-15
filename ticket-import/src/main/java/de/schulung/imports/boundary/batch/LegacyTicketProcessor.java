package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.LegacyTicket;
import de.schulung.imports.domain.TicketMigration;
import jakarta.batch.api.BatchProperty;
import jakarta.batch.api.chunk.ItemProcessor;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Translates a legacy ticket with the rules of the domain.
 * null filters it: the job counts it, but does not write
 * it. An InvalidLegacyTicketException skips it.
 */
@Named
@Dependent
public class LegacyTicketProcessor
    implements ItemProcessor {

  @Inject
  TicketMigration migration;

  /**
   * Slows down every item - so that a job runs long enough
   * to be stopped. 0 in real life.
   */
  @Inject
  @BatchProperty
  String itemDelayMillis;

  @Override
  public Object processItem(Object item)
      throws InterruptedException {
    pause();
    return migration
        .translate((LegacyTicket) item)
        .orElse(null);
  }

  private void pause() throws InterruptedException {
    long millis = itemDelayMillis == null
        ? 0
        : Long.parseLong(itemDelayMillis);
    if (millis > 0) {
      Thread.sleep(millis);
    }
  }
}
