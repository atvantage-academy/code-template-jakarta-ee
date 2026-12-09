package de.schulung.tickets.shared.interceptors;

import jakarta.annotation.Priority;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

/**
 * Fires the event named in @FireEvent after the method has returned.
 * The value in @FireEvent(Object.class) does not matter here: it is
 * @Nonbinding, so the interceptor applies to every @FireEvent.
 */
@FireEvent(Object.class)
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class FireEventInterceptor {

  @Inject
  Event<Object> events;

  @AroundInvoke
  public Object fireEvent(InvocationContext context) throws Exception {
    // If the method throws, we never get here: no event.
    Object result = context.proceed();
    FireEvent binding = context.getInterceptorBinding(FireEvent.class);
    events.fire(createEvent(binding.value(), context, result));
    return result;
  }

  // new TicketCreatedEvent(ticket) - by reflection, for any event type
  private static Object createEvent(
      Class<?> eventType,
      InvocationContext context,
      Object result
  ) throws ReflectiveOperationException {
    Class<?> resultType = context.getMethod().getReturnType();
    return eventType
        .getConstructor(resultType)
        .newInstance(result);
  }

}
