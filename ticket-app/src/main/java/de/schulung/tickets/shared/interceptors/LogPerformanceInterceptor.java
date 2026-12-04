package de.schulung.tickets.shared.interceptors;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Wraps every call to a method annotated with @LogPerformance: measures the time and logs
 * "TicketService.create took 3 ms". The container calls it through the proxy of the bean.
 * {@code @Priority} enables it for the whole application.
 */
@LogPerformance
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class LogPerformanceInterceptor {

  @AroundInvoke
  public Object logPerformance(InvocationContext context) throws Exception {
    long start = System.nanoTime();
    try {
      return context.proceed();
    } finally {
      long millis = (System.nanoTime() - start) / 1_000_000;
      Class<?> type = context.getMethod().getDeclaringClass();
      Logger.getLogger(type.getName()).log(Level.INFO, "{0}.{1} took {2} ms",
          new Object[]{type.getSimpleName(), context.getMethod().getName(), millis});
    }
  }
}
