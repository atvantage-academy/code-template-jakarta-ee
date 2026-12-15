package de.schulung.imports.boundary.batch;

import jakarta.batch.operations.JobOperator;
import jakarta.batch.operations.NoSuchJobExecutionException;
import jakarta.batch.runtime.JobExecution;
import jakarta.batch.runtime.Metric;
import jakarta.batch.runtime.StepExecution;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * Starts, stops and restarts the import job and reports its
 * state. Everything that knows the job by name is here -
 * the REST resource only calls it.
 */
@ApplicationScoped
public class ImportJobs {

  // The name of the job XML in META-INF/batch-jobs/
  static final String JOB = "legacy-import";

  // Since Jakarta Batch 2.1, CDI injects the JobOperator
  @Inject
  JobOperator operator;

  /**
   * @param chunkSize       null: the default of the job XML
   * @param skipLimit       null: the default of the job XML
   * @param itemDelayMillis null: no delay
   * @return the id of the job execution
   */
  public long start(
      Path inputFile,
      Integer chunkSize,
      Integer skipLimit,
      Long itemDelayMillis
  ) {
    Properties parameters = new Properties();
    parameters.setProperty("inputFile",
        inputFile.toAbsolutePath().toString());
    if (chunkSize != null) {
      parameters.setProperty("chunkSize",
          chunkSize.toString());
    }
    if (skipLimit != null) {
      parameters.setProperty("skipLimit",
          skipLimit.toString());
    }
    if (itemDelayMillis != null) {
      parameters.setProperty("itemDelayMillis",
          itemDelayMillis.toString());
    }
    return operator.start(JOB, parameters);
  }

  /**
   * Restarts a stopped or failed execution: a new
   * execution continues after its last checkpoint - with
   * the same parameters.
   *
   * @return the id of the new job execution
   */
  public long restart(long executionId) {
    return operator.restart(executionId,
        operator.getParameters(executionId));
  }

  /**
   * Asks the execution to stop: the step finishes its
   * current chunk, then the execution is STOPPED.
   */
  public void stop(long executionId) {
    operator.stop(executionId);
  }

  /**
   * @throws NoSuchJobExecutionException if there is no
   *                                     such execution
   */
  public ImportStatus status(long executionId) {
    JobExecution execution;
    try {
      execution = operator.getJobExecution(executionId);
    } catch (RuntimeException e) {
      // Liberty wraps the exception of the API in one of
      // its own - unwrap it
      if (e.getCause()
          instanceof NoSuchJobExecutionException unknown) {
        throw unknown;
      }
      throw e;
    }
    List<StepExecution> steps =
        operator.getStepExecutions(executionId);
    return new ImportStatus(
        executionId,
        execution.getBatchStatus().name(),
        execution.getExitStatus(),
        instant(execution.getStartTime()),
        instant(execution.getEndTime()),
        sum(steps, Metric.MetricType.READ_COUNT),
        sum(steps, Metric.MetricType.FILTER_COUNT),
        sum(steps, Metric.MetricType.READ_SKIP_COUNT)
            + sum(steps,
            Metric.MetricType.PROCESS_SKIP_COUNT),
        sum(steps, Metric.MetricType.WRITE_COUNT),
        sum(steps, Metric.MetricType.COMMIT_COUNT),
        sum(steps, Metric.MetricType.ROLLBACK_COUNT),
        rejected(steps)
    );
  }

  private static long sum(
      List<StepExecution> steps,
      Metric.MetricType type
  ) {
    return steps.stream()
        .flatMap(step -> Arrays.stream(step.getMetrics()))
        .filter(metric -> metric.getType() == type)
        .mapToLong(Metric::getValue)
        .sum();
  }

  // The legacy numbers that TicketWriter noted
  private static long rejected(List<StepExecution> steps) {
    return steps.stream()
        .map(StepExecution::getPersistentUserData)
        .filter(Collection.class::isInstance)
        .mapToLong(data -> ((Collection<?>) data).size())
        .sum();
  }

  private static Instant instant(Date date) {
    return date == null ? null : date.toInstant();
  }
}
