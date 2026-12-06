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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
  @Mock
  UserDirectory userDirectory;

  TicketService service;

  @BeforeEach
  void setUp() {
    service = new TicketService(sink, userDirectory, Ticket.Priority.LOW);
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
  void createWithoutPriorityUsesTheConfiguredDefault() {
    when(sink.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    Ticket created = service.create(new Ticket());

    assertEquals(Ticket.Priority.LOW, created.getPriority());
  }

  @Test
  void createKeepsAGivenPriority() {
    Ticket ticket = new Ticket();
    ticket.setPriority(Ticket.Priority.HIGH);
    when(sink.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    assertEquals(Ticket.Priority.HIGH, service.create(ticket).getPriority());
  }

  @Test
  void createWithKnownAssigneeSaves() {
    Ticket ticket = new Ticket();
    ticket.setAssignee("alice");
    when(userDirectory.exists("alice")).thenReturn(true);
    when(sink.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    assertEquals("alice", service.create(ticket).getAssignee());
  }

  @Test
  void createWithUnknownAssigneeIsRejected() {
    Ticket ticket = new Ticket();
    ticket.setAssignee("nobody");
    when(userDirectory.exists("nobody")).thenReturn(false);

    assertThrows(UnknownAssigneeException.class, () -> service.create(ticket));
    verify(sink, never()).save(any());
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
}
