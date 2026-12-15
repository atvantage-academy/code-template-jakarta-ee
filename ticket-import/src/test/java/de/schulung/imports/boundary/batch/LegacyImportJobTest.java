package de.schulung.imports.boundary.batch;

import de.schulung.imports.domain.Ticket;
import de.schulung.imports.domain.TicketMigration;
import de.schulung.imports.domain.TicketTarget;
import de.schulung.imports.domain.TicketTargetUnavailableException;
import jakarta.batch.operations.JobOperator;
import jakarta.inject.Inject;
import org.jberet.creation.BatchCDIExtension;
import org.jboss.weld.bootstrap.api.helpers.RegistrySingletonProvider;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.junit.MockBean;
import org.jboss.weld.junit5.EnableWeld;
import org.jboss.weld.junit5.WeldInitiator;
import org.jboss.weld.junit5.WeldSetup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Runs the real job from legacy-import.xml - without a
 * server. The other unit tests check each artifact on its
 * own; this one checks what only the job XML and the batch
 * runtime add: chunks, filter, skip, retry and checkpoint.
 * The container (Weld) only knows the classes the test
 * names and, instead of the real TicketTarget, a mock.
 * The batch runtime is JBeret, as in WildFly. Open Liberty
 * has its own: LegacyImportIT checks the job there.
 */
@EnableWeld
class LegacyImportJobTest {

  private static final Set<String> ENDED =
      Set.of("COMPLETED", "FAILED", "STOPPED");

  private final TicketTarget target =
      mock(TicketTarget.class);

  // JBeret looks for a container with this ID. Without it,
  // JBeret would start a second one, without the mock.
  @WeldSetup
  WeldInitiator weld = WeldInitiator
      .from(new Weld(
          RegistrySingletonProvider.STATIC_INSTANCE)
          .disableDiscovery()
          // JobOperator, JobContext, @BatchProperty
          .addExtension(new BatchCDIExtension())
          .beanClasses(
              ImportJobs.class,
              ImportJobListener.class,
              ImportProblemLogger.class,
              LegacyCsvReader.class,
              LegacyTicketProcessor.class,
              TicketWriter.class,
              TicketMigration.class))
      .addBeans(MockBean.of(target, TicketTarget.class))
      .build();

  @Inject
  JobOperator operator;
  @Inject
  ImportJobs jobs;

  @TempDir
  Path dir;

  @Test
  void filtersDoneTicketsAndSkipsBrokenLines()
      throws IOException {
    ImportStatus status = awaitEnd(start(
        "ALT-1;Eins;;NEU;;",
        "ALT-2;Zwei;;ERLEDIGT;;",
        "ALT-3;Drei;;UNBEKANNT;;",
        "ALT-4;zu;viele;Felder;NEU;;",
        "ALT-5;Fünf;;IN_ARBEIT;;"));

    assertThat(status.batchStatus()).isEqualTo("COMPLETED");
    assertThat(status.skipped()).isEqualTo(2);
    assertThat(status.written()).isEqualTo(2);
    verify(target).create(ticket("ALT-1"));
    verify(target).create(ticket("ALT-5"));
    verifyNoMoreInteractions(target);
  }

  @Test
  void retriesIfTheTargetIsUnavailable()
      throws IOException {
    doThrow(new TicketTargetUnavailableException("down", null))
        .doNothing()
        .when(target).create(ticket("ALT-1"));

    ImportStatus status =
        awaitEnd(start("ALT-1;Eins;;NEU;;"));

    assertThat(status.batchStatus()).isEqualTo("COMPLETED");
    verify(target, times(2)).create(ticket("ALT-1"));
  }

  @Test
  void restartContinuesAfterTheLastCheckpoint()
      throws IOException {
    // Neither skippable nor retryable: the job fails in
    // the second chunk
    doThrow(new IllegalStateException("crash"))
        .doNothing()
        .when(target).create(ticket("ALT-4"));

    long failed = start(
        "ALT-1;Eins;;NEU;;",
        "ALT-2;Zwei;;NEU;;",
        "ALT-3;Drei;;NEU;;",
        "ALT-4;Vier;;NEU;;");
    assertThat(awaitEnd(failed).batchStatus())
        .isEqualTo("FAILED");

    ImportStatus status = awaitEnd(jobs.restart(failed));

    assertThat(status.batchStatus()).isEqualTo("COMPLETED");
    // The first chunk was committed. The second one is
    // written again as a whole - also ALT-3, which had
    // arrived: hence the promise of TicketTarget
    verify(target).create(ticket("ALT-1"));
    verify(target).create(ticket("ALT-2"));
    verify(target, times(2)).create(ticket("ALT-3"));
    verify(target, times(2)).create(ticket("ALT-4"));
  }

  // Two items per chunk
  private long start(String... lines) throws IOException {
    Path file = dir.resolve("legacy.csv");
    Files.writeString(file, LegacyCsvFormat.HEADER + "\n"
        + String.join("\n", lines) + "\n");
    Properties parameters = new Properties();
    parameters.setProperty("inputFile", file.toString());
    parameters.setProperty("chunkSize", "2");
    return operator.start(ImportJobs.JOB, parameters);
  }

  // The job runs in a thread of its own
  private ImportStatus awaitEnd(long executionId) {
    return await().until(
        () -> jobs.status(executionId),
        status -> ENDED.contains(status.batchStatus()));
  }

  private static Ticket ticket(String legacyId) {
    return argThat(ticket -> ticket != null
        && legacyId.equals(ticket.legacyId()));
  }
}
