package de.schulung.tickets.boundary.health;

import de.schulung.tickets.domain.TicketService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/**
 * Ready means: the tickets can be read. If the database is not reachable, the platform
 * (e.g. Kubernetes) sends no more requests to this instance - but does not restart it.
 */
@Readiness
@ApplicationScoped
public class DatabaseReadinessCheck implements HealthCheck {

  @Inject
  TicketService ticketService;

  @Override
  public HealthCheckResponse call() {
    try {
      long count = ticketService.count();
      return HealthCheckResponse.named("tickets-database")
          .up()
          .withData("tickets", count)
          .build();
    } catch (RuntimeException e) {
      return HealthCheckResponse.named("tickets-database")
          .down()
          .withData("error", e.getMessage())
          .build();
    }
  }
}
