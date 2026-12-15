package de.schulung.imports.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TicketMigrationTest {

  private static final LocalDate TODAY =
      LocalDate.of(2027, 1, 15);

  @Mock
  TicketTarget target;

  TicketMigration migration;

  @BeforeEach
  void setUp() {
    migration = new TicketMigration();
    migration.target = target;
    migration.clock = Clock.fixed(
        TODAY.atStartOfDay().toInstant(ZoneOffset.UTC),
        ZoneOffset.UTC);
  }

  private static LegacyTicket legacy(
      String status,
      String priority,
      String dueDate
  ) {
    return new LegacyTicket("ALT-000001",
        " Drucker streikt ", "Papierstau",
        status, priority, dueDate);
  }

  @Test
  void translatesAnOpenTicket() {
    assertThat(migration.translate(
        legacy("NEU", "1", "31.01.2027")))
        .contains(new Ticket("ALT-000001",
            "Drucker streikt", "Papierstau",
            Ticket.Priority.HIGH,
            LocalDate.of(2027, 1, 31)));
  }

  @Test
  void leavesTicketsThatAreDone() {
    assertThat(migration.translate(
        legacy("ERLEDIGT", "1", "")))
        .isEmpty();
  }

  @Test
  void leavesThePriorityToTheTicketAppIfThereIsNone() {
    assertThat(migration.translate(legacy("IN_ARBEIT", "", "")))
        .hasValueSatisfying(ticket -> {
          assertThat(ticket.priority()).isNull();
          assertThat(ticket.dueDate()).isNull();
        });
  }

  @Test
  void dropsADueDateThatHasPassed() {
    assertThat(migration.translate(
        legacy("NEU", "2", "14.01.2027")))
        .hasValueSatisfying(ticket ->
            assertThat(ticket.dueDate()).isNull());
  }

  @Test
  void rejectsAnUnknownStatus() {
    assertThatThrownBy(() -> migration.translate(
        legacy("WARTEND", "2", "")))
        .isInstanceOf(InvalidLegacyTicketException.class)
        .hasMessageContaining("WARTEND");
  }

  @Test
  void rejectsAnImpossibleDate() {
    assertThatThrownBy(() -> migration.translate(
        legacy("NEU", "2", "31.02.2027")))
        .isInstanceOf(InvalidLegacyTicketException.class)
        .hasMessageContaining("31.02.2027");
  }

  @Test
  void rejectsATicketWithoutTitle() {
    LegacyTicket legacy = new LegacyTicket("ALT-000002",
        " ", "", "NEU", "", "");
    assertThatThrownBy(() -> migration.translate(legacy))
        .isInstanceOf(InvalidLegacyTicketException.class)
        .hasMessage("ALT-000002: no title");
  }

  @Test
  void transfersToTheTarget() {
    Ticket ticket = new Ticket("ALT-000001", "Drucker",
        null, null, null);
    migration.transfer(ticket);
    verify(target).create(ticket);
  }
}
