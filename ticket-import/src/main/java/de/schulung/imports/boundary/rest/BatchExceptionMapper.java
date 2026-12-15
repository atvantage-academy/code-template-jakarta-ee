package de.schulung.imports.boundary.rest;

import jakarta.batch.operations.BatchRuntimeException;
import jakarta.batch.operations.JobExecutionAlreadyCompleteException;
import jakarta.batch.operations.JobExecutionNotMostRecentException;
import jakarta.batch.operations.JobExecutionNotRunningException;
import jakarta.batch.operations.JobRestartException;
import jakarta.batch.operations.NoSuchJobExecutionException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Turns the exceptions of the JobOperator into status
 * codes: an unknown execution is 404; an execution in the
 * wrong state for the request - restarting a completed one,
 * stopping one that is not running - is 409.
 */
@Provider
public class BatchExceptionMapper
    implements ExceptionMapper<BatchRuntimeException> {

  @Override
  public Response toResponse(BatchRuntimeException e) {
    return Response.status(statusOf(e))
        .type(MediaType.APPLICATION_JSON)
        .entity(Map.of("message",
            String.valueOf(e.getMessage())))
        .build();
  }

  static int statusOf(BatchRuntimeException e) {
    if (e instanceof NoSuchJobExecutionException) {
      return 404;
    }
    if (e instanceof JobRestartException
        || e instanceof JobExecutionAlreadyCompleteException
        || e instanceof JobExecutionNotMostRecentException
        || e instanceof JobExecutionNotRunningException) {
      return 409;
    }
    return 500;
  }
}
