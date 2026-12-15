package de.schulung.tickets.boundary.rest;

import jakarta.json.JsonException;
import jakarta.json.bind.JsonbException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ConstrainedTo;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.RuntimeType;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.ReaderInterceptor;
import jakarta.ws.rs.ext.ReaderInterceptorContext;

import java.io.IOException;

/**
 * A request body that cannot be read - broken JSON, an unknown
 * priority, an id that is no UUID - is a mistake of the client:
 * 400 instead of 500. BadRequestExceptionMapper turns it into a
 * problem description.
 * <p>
 * Here and not in an ExceptionMapper for ProcessingException:
 * the REST client throws that one as well, and a failed call of
 * ours is no mistake of the client.
 */
@Provider
@ConstrainedTo(RuntimeType.SERVER)
public class UnreadableBodyInterceptor
    implements ReaderInterceptor {

  @Override
  public Object aroundReadFrom(
      ReaderInterceptorContext context
  ) throws IOException {
    try {
      return context.proceed();
    } catch (ProcessingException
             | JsonbException
             | JsonException e) {
      // The cause names classes of the application - it is not
      // for the client.
      throw new BadRequestException(
          "The request body cannot be read.", e);
    }
  }

}
