package de.schulung.tickets.shared.idempotency;

import java.lang.reflect.Type;

/**
 * Turns the result of an idempotent method into text for
 * storing, and back for a repetition. The interceptor asks
 * all mappers (CDI beans) for the return type of the method;
 * without one that supports it, it uses JSON-B.
 * <p>
 * A layer brings a mapper for the types that JSON-B cannot
 * store - the REST boundary one for Response.
 */
public interface IdempotentResultMapper {

  boolean supports(Class<?> type);

  /**
   * @return the result as text, or null if it must not be
   * recorded - the key stays free for a corrected call
   */
  String toStored(Object result);

  Object fromStored(String stored, Type type);

}
