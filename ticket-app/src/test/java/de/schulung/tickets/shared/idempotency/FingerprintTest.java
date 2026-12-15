package de.schulung.tickets.shared.idempotency;

import jakarta.interceptor.InvocationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Which arguments make up the fingerprint - without server:
 * the InvocationContext is a mock. The hash itself needs an
 * implementation of JSON-B; IdempotencyIT checks it against
 * the server.
 */
@ExtendWith(MockitoExtension.class)
class FingerprintTest {

  @Mock
  InvocationContext context;

  // Methods to stand for intercepted ones.
  void withIgnored(
      String ticket,
      @Fingerprint.Ignore Object uriInfo
  ) {
  }

  void withoutIgnored(String ticket, Object uriInfo) {
  }

  private void call(String method) throws Exception {
    when(context.getMethod()).thenReturn(
        FingerprintTest.class.getDeclaredMethod(
            method, String.class, Object.class)
    );
    when(context.getParameters())
        .thenReturn(new Object[]{"ticket", "uri"});
  }

  @Test
  void ignoredParameterIsLeftOut() throws Exception {
    call("withIgnored");

    assertThat(Fingerprint.arguments(context))
        .containsExactly("ticket");
  }

  @Test
  void withoutIgnoreAllParametersCount() throws Exception {
    call("withoutIgnored");

    assertThat(Fingerprint.arguments(context))
        .containsExactly("ticket", "uri");
  }

}
