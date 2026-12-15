package de.schulung.imports.boundary.batch;

import java.time.Instant;

/**
 * The state of one execution of the import, from the job
 * repository.
 *
 * @param batchStatus STARTING, STARTED, STOPPING, STOPPED,
 *                    FAILED, COMPLETED or ABANDONED
 * @param read        lines read in this execution
 * @param filtered    tickets not migrated (done) - Liberty
 *                    counts skipped lines here as well
 * @param skipped     lines skipped (broken or invalid)
 * @param written     tickets handed to the ticket app
 * @param commits     chunks committed - checkpoints
 * @param rollbacks   chunks rolled back
 * @param rejected    tickets the ticket app rejected - in
 *                    all executions of this import so far
 */
public record ImportStatus(
    long executionId,
    String batchStatus,
    String exitStatus,
    Instant startTime,
    Instant endTime,
    long read,
    long filtered,
    long skipped,
    long written,
    long commits,
    long rollbacks,
    long rejected
) {
}
