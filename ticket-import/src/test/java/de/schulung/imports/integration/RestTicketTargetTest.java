package de.schulung.imports.integration;

import de.schulung.imports.domain.Ticket;
import de.schulung.imports.domain.TicketRejectedException;
import de.schulung.imports.domain.TicketTargetUnavailableException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestTicketTargetTest {

  @Mock
  TicketsClient client;
  @InjectMocks
  RestTicketTarget target;

  private final Ticket ticket = new Ticket("ALT-000042",
      "Drucker streikt", null, Ticket.Priority.HIGH,
      LocalDate.of(2027, 1, 31));

  // Mocks: a real Response needs a JAX-RS implementation
  private static WebApplicationException status(int code) {
    Response response = mock(Response.class);
    when(response.getStatus()).thenReturn(code);
    WebApplicationException e =
        mock(WebApplicationException.class);
    when(e.getResponse()).thenReturn(response);
    return e;
  }

  @Test
  void sendsTheLegacyNumberAsIdempotencyKey() {
    when(client.create(anyString(), any()))
        .thenReturn(mock(Response.class));
    target.create(ticket);
    verify(client).create("legacy-import:ALT-000042",
        new TicketDto("Drucker streikt", null, "HIGH",
            LocalDate.of(2027, 1, 31)));
  }

  @Test
  void isRejectedIfTheKeyCameWithOtherData() {
    WebApplicationException unprocessable = status(422);
    when(client.create(anyString(), any()))
        .thenThrow(unprocessable);
    assertThatThrownBy(() -> target.create(ticket))
        .isInstanceOf(TicketRejectedException.class);
  }

  @Test
  void isUnavailableWhileTheSameKeyIsInProgress() {
    WebApplicationException conflict = status(409);
    when(client.create(anyString(), any()))
        .thenThrow(conflict);
    assertThatThrownBy(() -> target.create(ticket))
        .isInstanceOf(TicketTargetUnavailableException.class);
  }

  @Test
  void isUnavailableWithoutConnection() {
    when(client.create(anyString(), any()))
        .thenThrow(new ProcessingException("refused"));
    assertThatThrownBy(() -> target.create(ticket))
        .isInstanceOf(TicketTargetUnavailableException.class);
  }
}
