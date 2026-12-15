package de.schulung.tickets.shared.idempotency;

import jakarta.interceptor.InvocationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static de.schulung.tickets.shared.idempotency.IdempotencyKeyException.Reason.MISSING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * What the interceptor does without a key - without server:
 * the InvocationContext is a mock. The paths with a
 * key need the server (IdempotencyIT): only there do
 * transaction and database work together.
 */
@ExtendWith(MockitoExtension.class)
class IdempotencyInterceptorTest {

  // Two marked classes, only to get the annotation with
  // either value - as CDI hands it to the interceptor.
  @Idempotent
  static class Required {
  }

  @Idempotent(required = false)
  static class Optional {
  }

  @Idempotent(operation = "create-ticket")
  static class Named {
  }

  // A method to stand for the intercepted one.
  void createTicket() {
  }

  @Mock
  IdempotentExecution execution;
  @Mock
  InvocationContext context;
  // A real holder: nobody has put a key into it.
  @Spy
  IdempotencyKeyHolder holder = new IdempotencyKeyHolder();

  @InjectMocks
  IdempotencyInterceptor interceptor;

  private void bindingFrom(Class<?> marked) {
    when(context.getInterceptorBinding(Idempotent.class))
        .thenReturn(marked.getAnnotation(Idempotent.class));
  }

  @Test
  void missingKeyIsAnErrorByDefault() throws Exception {
    bindingFrom(Required.class);

    assertThatThrownBy(() -> interceptor.runOnce(context))
        .isInstanceOf(IdempotencyKeyException.class)
        .extracting("reason")
        .isEqualTo(MISSING);
    verify(context, never()).proceed();
    verifyNoInteractions(execution);
  }

  @Test
  void missingKeyRunsMethodIfNotRequired() throws Exception {
    bindingFrom(Optional.class);
    when(context.proceed()).thenReturn("result");

    assertThat(interceptor.runOnce(context))
        .isEqualTo("result");
    verifyNoInteractions(execution);
  }

  @Test
  void operationIsTakenFromTheAnnotation() {
    bindingFrom(Named.class);

    assertThat(IdempotencyInterceptor.operationOf(context))
        .isEqualTo("create-ticket");
  }

  @Test
  void operationDefaultsToTheMethodName() throws Exception {
    bindingFrom(Required.class);
    when(context.getMethod()).thenReturn(
        IdempotencyInterceptorTest.class
            .getDeclaredMethod("createTicket")
    );

    assertThat(IdempotencyInterceptor.operationOf(context))
        .isEqualTo("createTicket");
  }

  @Test
  void blankKeyCountsAsMissing() {
    holder.setKey("  ");
    bindingFrom(Required.class);

    assertThatThrownBy(() -> interceptor.runOnce(context))
        .isInstanceOf(IdempotencyKeyException.class);
  }

}
