package de.schulung.tickets.domain;

/**
 * A ticket must not be assigned to someone the user directory does not know.
 */
public class UnknownAssigneeException extends RuntimeException {

  private final String assignee;

  public UnknownAssigneeException(String assignee) {
    super("Unknown assignee: " + assignee);
    this.assignee = assignee;
  }

  public String getAssignee() {
    return assignee;
  }
}
