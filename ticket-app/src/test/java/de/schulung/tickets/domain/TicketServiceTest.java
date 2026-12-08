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
import static org.mockito.ArgumentMatchers.any;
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
  void deleteAsksTheSink() {
    UUID id = UUID.randomUUID();
    when(sink.deleteById(id))
        .thenReturn(true);

    assertThat(service.delete(id))
        .isTrue();
    verify(sink).deleteById(id);
  }
}
