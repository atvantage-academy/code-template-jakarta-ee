package de.schulung.imports.boundary.batch;

import jakarta.batch.api.listener.JobListener;
import jakarta.batch.runtime.context.JobContext;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.logging.Logger;

/**
 * Logs the start and the end of every job execution.
 * afterJob() is where a job cleans up - the batch runtime
 * calls it when the job completes, fails or is stopped.
 * Whether the batch status is final at that moment depends
 * on the implementation: WildFly shows COMPLETED or
 * STOPPED, Liberty still STARTED or STOPPING.
 */
@Named
@Dependent
public class ImportJobListener implements JobListener {

  private static final Logger LOG =
      Logger.getLogger(ImportJobListener.class.getName());

  @Inject
  JobContext job;

  @Override
  public void beforeJob() {
    LOG.info(() -> "Import " + job.getExecutionId()
        + " started");
  }

  @Override
  public void afterJob() {
    LOG.info(() -> "Import " + job.getExecutionId()
        + " ending, batch status so far: "
        + job.getBatchStatus());
  }
}
