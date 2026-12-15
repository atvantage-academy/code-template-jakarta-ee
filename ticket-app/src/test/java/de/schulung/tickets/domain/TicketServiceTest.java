package de.schulung.tickets.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * A unit test of the domain - without server, without database. Simple because
 * TicketService depends on the interface TicketSink: one mock instead of a chain of
 * mocks for every query of the EntityManager.
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

  @Mock
  TicketSink sink;
  @Mock
  UserDirectory userDirectory;

  // The settings of the domain: a mock, so each test says
  // which value it needs.
  @Mock
  DomainConfig config;

  @InjectMocks
  TicketService service;

  @Test
  void createSetsCreationTimeAndSaves() {
    Ticket ticket = new Ticket();
    when(sink.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    LocalDateTime before = LocalDateTime.now();
    Ticket created = service.create(ticket);

    assertThat(created.getCreatedAt())
        .isNotNull()
        .isAfterOrEqualTo(before);
    verify(sink).save(ticket);
  }

  @Test
  void createWithoutPriorityUsesTheConfiguredDefault() {
    when(config.getDefaultPriority())
        .thenReturn(Ticket.Priority.LOW);
    when(sink.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Ticket created = service.create(new Ticket());

    assertThat(created.getPriority())
        .isEqualTo(Ticket.Priority.LOW);
  }

  @Test
  void createKeepsAGivenPriority() {
    Ticket ticket = new Ticket();
    ticket.setPriority(Ticket.Priority.HIGH);
    when(sink.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    assertThat(service.create(ticket).getPriority())
        .isEqualTo(Ticket.Priority.HIGH);
  }

  @Test
  void createWithKnownAssigneeSaves() {
    Ticket ticket = new Ticket();
    ticket.setAssignee("alice");
    when(userDirectory.exists("alice"))
        .thenReturn(true);
    when(sink.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    assertThat(service.create(ticket).getAssignee())
        .isEqualTo("alice");
  }

  @Test
  void createWithUnknownAssigneeIsRejected() {
    Ticket ticket = new Ticket();
    ticket.setAssignee("nobody");
    when(userDirectory.exists("nobody"))
        .thenReturn(false);

    assertThatThrownBy(() -> service.create(ticket))
        .isInstanceOf(UnknownAssigneeException.class);
    verify(sink, never()).save(any());
  }

  @Test
  void findByIdAsksTheSink() {
    UUID id = UUID.randomUUID();
    Ticket ticket = new Ticket();
    when(sink.findById(id))
        .thenReturn(Optional.of(ticket));

    assertThat(service.findById(id))
        .containsSame(ticket);
  }

  @Test
  void findByStatusAsksTheSink() {
    Ticket ticket = new Ticket();
    when(sink.findByStatus(Ticket.Status.OPEN))
        .thenReturn(Stream.of(ticket));

    assertThat(service.findByStatus(Ticket.Status.OPEN))
        .containsExactly(ticket);
  }

  @Test
  void changeStatusUpdatesTheTicket() {
    UUID id = UUID.randomUUID();
    Ticket ticket = new Ticket();
    ticket.setStatus(Ticket.Status.OPEN);
    when(sink.findById(id))
        .thenReturn(Optional.of(ticket));
    when(sink.update(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    Ticket changed = service.changeStatus(id, Ticket.Status.DONE).orElseThrow();

    assertThat(changed.getStatus())
        .isEqualTo(Ticket.Status.DONE);
    verify(sink).update(ticket);
  }

  @Test
  void changeStatusOfUnknownTicketIsEmpty() {
    UUID id = UUID.randomUUID();
    when(sink.findById(id))
        .thenReturn(Optional.empty());

    assertThat(service.changeStatus(id, Ticket.Status.DONE))
        .isEmpty();
  }

  @Test
  void deleteAsksTheSink() {
    UUID id = UUID.randomUUID();
    when(sink.deleteById(id))
        .thenReturn(true);

    assertThat(service.delete(id))
        .isTrue();
    verify(sink).deleteById(id);
  }
}
