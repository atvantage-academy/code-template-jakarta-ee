package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * How a ticket is stored: table and columns, no business rules.
 */
@Getter
@Setter
@Entity
@Table(name = "TICKET")
public class TicketEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private String title;
  private String description;
  @Enumerated(EnumType.STRING)
  private Ticket.Status status;
  @Enumerated(EnumType.STRING)
  private Ticket.Priority priority;
  private LocalDate dueDate;
  private LocalDateTime createdAt;
}
