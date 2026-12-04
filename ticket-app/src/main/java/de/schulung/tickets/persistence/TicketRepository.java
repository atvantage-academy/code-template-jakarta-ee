package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.OrderBy;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.List;
import java.util.UUID;

/**
 * A Jakarta Data repository: only the interface - Open Liberty generates the implementation.
 * CrudRepository brings findById, insert, save, deleteById and more. It belongs to the
 * persistence layer and works with the entity - the domain never sees it.
 */
@Repository(dataStore = "java:comp/env/persistence/tickets")
public interface TicketRepository extends CrudRepository<TicketEntity, UUID> {

  // Query by method name: the condition comes from the name of the method.
  @OrderBy("createdAt")
  List<TicketEntity> findByStatus(Ticket.Status status);

  // @Find without parameters: all entities - here sorted.
  @Find
  @OrderBy("createdAt")
  List<TicketEntity> findAllSorted();

  // A query in JDQL, the query language of Jakarta Data.
  @Query("SELECT COUNT(THIS) FROM TicketEntity")
  long countAll();
}
