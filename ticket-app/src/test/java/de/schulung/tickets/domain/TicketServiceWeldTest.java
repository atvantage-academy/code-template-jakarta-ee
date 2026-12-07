package de.schulung.tickets.domain;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The same kind of test as TicketServiceTest, but in a CDI container (Weld) in the test JVM -
 * still without server and database. The container only knows the classes the test names:
 * the TicketService and, instead of the real TicketSink, a mock. Unlike @InjectMocks, the
 * container checks every injection point: a missing bean fails the test right away.
 */
@EnableAutoWeld
@AddBeanClasses(TicketService.class)
@ExtendWith(MockitoExtension.class)
class TicketServiceWeldTest {

  // Mockito creates the mocks, @Produces hands them to the container as beans.
  @Produces
  @Mock
  TicketSink sink;

  @Inject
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
}
