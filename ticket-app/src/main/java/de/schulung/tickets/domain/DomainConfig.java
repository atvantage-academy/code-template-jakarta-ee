package de.schulung.tickets.domain;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * The settings of the domain, in one place. The services get
 * them from here instead of reading the configuration
 * themselves: the compiler shows where a setting is used,
 * renaming a key touches one class, and a new setting of the
 * domain has an obvious home. Settings of other layers live
 * in their own layer; settings all layers share in shared.
 */
@ApplicationScoped
public class DomainConfig {

  // The priority of a new ticket if nobody gives one
  @Inject
  @ConfigProperty(
      name = "tickets.default-priority",
      defaultValue = "MEDIUM"
  )
  Ticket.Priority defaultPriority;

  // A method, not the field: whoever injects this bean gets
  // a proxy, whose own fields are empty.
  public Ticket.Priority getDefaultPriority() {
    return defaultPriority;
  }

}
