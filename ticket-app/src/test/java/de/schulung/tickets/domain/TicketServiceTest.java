package de.schulung.tickets.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * A unit test of the domain - without server, without database. Possible only because
 * TicketService gets its TicketSink through the constructor.
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

  private static final UUID ID = UUID.randomUUID();

  @Mock
  TicketSink sink;

  TicketService service;

  @BeforeEach
  void setUp() {
    service = new TicketService(sink);
  }

  @Test
  void createSetsCreationTimeAndSaves() {
    Ticket ticket = new Ticket();
    when(sink.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    LocalDateTime before = LocalDateTime.now();
    Ticket created = service.create(ticket);

    assertNotNull(created.getCreatedAt());
    assertTrue(!created.getCreatedAt().isBefore(before));
    verify(sink).save(ticket);
  }

  @Test
  void findByIdAsksTheSink() {
    Ticket ticket = new Ticket();
    when(sink.findById(ID)).thenReturn(Optional.of(ticket));

    assertSame(ticket, service.findById(ID).orElseThrow());
  }

  @Test
  void findByStatusAsksTheSink() {
    Ticket ticket = new Ticket();
    when(sink.findByStatus(Ticket.Status.OPEN)).thenReturn(Stream.of(ticket));

    assertEquals(List.of(ticket), service.findByStatus(Ticket.Status.OPEN).toList());
  }

  @Test
  void changeStatusUpdatesTheTicket() {
    Ticket ticket = new Ticket();
    ticket.setStatus(Ticket.Status.OPEN);
    when(sink.findById(ID)).thenReturn(Optional.of(ticket));
    when(sink.update(any())).thenAnswer(invocation -> invocation.getArgument(0));

    Ticket changed = service.changeStatus(ID, Ticket.Status.DONE).orElseThrow();

    assertEquals(Ticket.Status.DONE, changed.getStatus());
    verify(sink).update(ticket);
  }

  @Test
  void changeStatusOfUnknownTicketIsEmpty() {
    when(sink.findById(ID)).thenReturn(Optional.empty());

    assertTrue(service.changeStatus(ID, Ticket.Status.DONE).isEmpty());
  }
}
