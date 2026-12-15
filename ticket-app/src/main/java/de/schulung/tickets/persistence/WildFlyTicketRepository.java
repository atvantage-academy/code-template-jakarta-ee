package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.OrderBy;
import jakarta.data.repository.Repository;

import java.util.List;
import java.util.UUID;

/**
 * The repository on WildFly. Hibernate generates the implementation while compiling (annotation
 * processor in the profile wildfly) and uses the only persistence unit - no dataStore. The
 * profile wildfly compiles this interface instead of TicketRepository as the repository; the
 * profile liberty does not compile it at all.
 */
@Repository
public interface WildFlyTicketRepository extends CrudRepository<TicketEntity, UUID>, TicketRepository {

  // Hibernate does not support query by method name (optional in Jakarta Data 1.0):
  // @Find with @By names the attribute instead.
  @Override
  @Find
  @OrderBy("createdAt")
  List<TicketEntity> findByStatus(@By("status") Ticket.Status status);
}
