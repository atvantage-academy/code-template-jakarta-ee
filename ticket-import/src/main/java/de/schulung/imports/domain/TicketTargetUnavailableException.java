package de.schulung.imports.domain;

/**
 * The target cannot take the ticket now - it cannot be
 * reached, or it is busy with the same ticket. Trying
 * again later may help: the job retries
 * (retryable-exception-classes in legacy-import.xml).
 */
public class TicketTargetUnavailableException
    extends RuntimeException {

  public TicketTargetUnavailableException(
      String message,
      Throwable cause
  ) {
    super(message, cause);
  }
}
