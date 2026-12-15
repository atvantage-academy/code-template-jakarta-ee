package de.schulung.imports.boundary.batch;

import jakarta.batch.api.chunk.listener.RetryWriteListener;
import jakarta.batch.api.chunk.listener.SkipProcessListener;
import jakarta.batch.api.chunk.listener.SkipReadListener;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import java.util.List;
import java.util.logging.Logger;

/**
 * Logs what the job skips and when it retries. One listener
 * for three events: the batch runtime calls every listener
 * interface that the class implements.
 */
@Named
@Dependent
public class ImportProblemLogger implements
    SkipReadListener,
    SkipProcessListener,
    RetryWriteListener {

  private static final Logger LOG =
      Logger.getLogger(ImportProblemLogger.class.getName());

  // A short pause before a retry gives the ticket app a
  // moment to come back
  private static final long RETRY_PAUSE_MILLIS = 1000;

  @Override
  public void onSkipReadItem(Exception e) {
    LOG.warning(() -> "Skipped: " + e.getMessage());
  }

  @Override
  public void onSkipProcessItem(Object item, Exception e) {
    LOG.warning(() -> "Skipped: " + e.getMessage());
  }

  @Override
  public void onRetryWriteException(
      List<Object> items,
      Exception e
  ) throws InterruptedException {
    LOG.warning(() -> "Retrying " + items.size()
        + " tickets: " + e.getMessage());
    Thread.sleep(RETRY_PAUSE_MILLIS);
  }
}
