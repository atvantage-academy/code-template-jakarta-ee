package de.schulung.tickets.domain;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * A unit test of the TicketService: no server, no database.
 * Mockito replaces the EntityManager and sets it into the
 * field of the service (@InjectMocks).
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

  @Mock
  EntityManager entityManager;

  @InjectMocks
  TicketService service;

  @Test
  void createSetsCreationTimeAndPersists() {
    Ticket ticket = new Ticket();

    // @Valid and @Transactional do nothing here:
    // there is no container to act on them.
    Ticket created = service.create(ticket);

    assertThat(created.getCreatedAt())
        .isNotNull();
    verify(entityManager).persist(ticket);
  }

  @Test
  void findByIdIsEmptyForUnknownTicket() {
    // The mock would return null anyway - stating it
    // makes the test read like the requirement.
    UUID id = UUID.randomUUID();
    when(entityManager.find(Ticket.class, id))
        .thenReturn(null);

    assertThat(service.findById(id))
        .isEmpty();
  }

  @Test
  void findAllReturnsTheTicketsOfTheQuery() {
    // A query is a chain of calls -
    // every link needs its own mock.
    TypedQuery<Ticket> query = mock();
    when(entityManager.createQuery(
        anyString(),
        eq(Ticket.class)))
        .thenReturn(query);
    when(query.getResultList())
        .thenReturn(List.of(new Ticket()));

    assertThat(service.findAll())
        .hasSize(1);
  }

  @Test
  void findByStatusPassesTheStatus() {
    TypedQuery<Ticket> query = mock();
    when(entityManager.createQuery(
        anyString(),
        eq(Ticket.class)))
        .thenReturn(query);
    when(query.setParameter(anyString(), any()))
        .thenReturn(query);

    service.findByStatus(Ticket.Status.DONE);

    verify(query).setParameter("status", Ticket.Status.DONE);
  }
}
