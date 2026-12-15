package de.schulung.imports.domain;

/**
 * Where the imported tickets go - without knowing how they
 * get there. The domain defines this interface; an adapter
 * in the outer ring implements it (dependency inversion).
 * <p>
 * The promise: create() may be called more than once for
 * the same ticket - after a restart of the job, say. The
 * ticket is created only once all the same.
 */
public interface TicketTarget {

  /**
   * Creates the ticket, once per legacy number.
   *
   * @throws TicketRejectedException          if the target
   *                                          refuses it -
   *                                          trying again
   *                                          will not help
   * @throws TicketTargetUnavailableException if the target
   *                                          cannot take it
   *                                          now - trying
   *                                          again may help
   */
  void create(Ticket ticket);
}
