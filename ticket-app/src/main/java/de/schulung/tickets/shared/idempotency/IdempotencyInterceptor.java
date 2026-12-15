package de.schulung.tickets.shared.idempotency;

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.lang.reflect.Method;

import static de.schulung.tickets.shared.idempotency.IdempotencyKeyException.Reason.MISSING;

/**
 * Runs a method marked with @Idempotent only once per key.
 * It works with any method in any layer:
 * <ul>
 * <li>the key comes from the IdempotencyKeyHolder, its
 * operation from @Idempotent (or the name of the method) -
 * a key counts only together with its operation,</li>
 * <li>the fingerprint covers all arguments, except those
 * marked with @Fingerprint.Ignore,</li>
 * <li>the result is stored by an IdempotentResultMapper for
 * the return type, or as JSON.</li>
 * </ul>
 * Without a key, it throws an IdempotencyKeyException
 * (MISSING) - unless the method says
 * {@code @Idempotent(required = false)}, then the method runs
 * as before, without idempotency.
 * <p>
 * Why an interceptor: it runs around the method - only so
 * can the call and the record of its key happen in one
 * transaction (IdempotentExecution).
 */
@Idempotent
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class IdempotencyInterceptor {

  // Created on first use, not when the class is loaded: a
  // unit test of the paths without a key needs no
  // implementation of JSON-B.
  private static final class Json {
    static final Jsonb JSONB = JsonbBuilder.create();
  }

  @Inject
  IdempotentExecution execution;
  // Filled by whoever received the request.
  @Inject
  IdempotencyKeyHolder holder;
  // All mappers the application brings, whatever their type.
  @Inject
  @Any
  Instance<IdempotentResultMapper> mappers;

  @AroundInvoke
  public Object runOnce(InvocationContext context)
      throws Exception {
    String key = holder.getKey();
    if (key == null || key.isBlank()) {
      // No key: an error, or - if the method allows it -
      // no idempotency, the method runs as before.
      if (isRequired(context)) {
        throw new IdempotencyKeyException(MISSING, null);
      }
      return context.proceed();
    }
    Method method = context.getMethod();
    String operation = operationOf(context);
    IdempotentResultMapper mapper =
        findMapper(method.getReturnType());
    // The result of a fresh call: returned as it is. Only a
    // repetition is rebuilt from the stored text.
    Object[] fresh = new Object[1];
    String stored = execution.executeOnce(
        operation,
        key,
        Fingerprint.of(context),
        () -> {
          fresh[0] = proceed(context);
          return toStored(mapper, fresh[0]);
        }
    );
    return fresh[0] != null
        ? fresh[0]
        : fromStored(mapper, stored, method);
  }

  // The operation the key belongs to: as given in
  // @Idempotent, otherwise the name of the method. Package
  // private for the unit test.
  static String operationOf(InvocationContext context) {
    Idempotent idempotent = context
        .getInterceptorBinding(Idempotent.class);
    String operation = idempotent == null
        ? ""
        : idempotent.operation();
    return operation.isBlank()
        ? context.getMethod().getName()
        : operation;
  }

  // The annotation as it stands at the method or its class,
  // with its value - getInterceptorBinding is new in Jakarta
  // Interceptors 2.2 (Jakarta EE 11) and spares us searching
  // method and class by reflection.
  private static boolean isRequired(InvocationContext context) {
    Idempotent idempotent = context
        .getInterceptorBinding(Idempotent.class);
    return idempotent == null || idempotent.required();
  }

  // null: no mapper of the application supports the type -
  // then JSON-B.
  private IdempotentResultMapper findMapper(Class<?> type) {
    return mappers.stream()
        .filter(mapper -> mapper.supports(type))
        .findFirst()
        .orElse(null);
  }

  private static String toStored(
      IdempotentResultMapper mapper,
      Object result
  ) {
    return mapper != null
        ? mapper.toStored(result)
        : Json.JSONB.toJson(result);
  }

  private static Object fromStored(
      IdempotentResultMapper mapper,
      String stored,
      Method method
  ) {
    return mapper != null
        ? mapper.fromStored(stored, method.getGenericReturnType())
        : Json.JSONB.fromJson(stored, method.getGenericReturnType());
  }

  // proceed() declares Exception, a Supplier may not throw
  // it. The intercepted methods throw only unchecked ones
  // (validation, NotFound) - they pass unchanged.
  private static Object proceed(InvocationContext context) {
    try {
      return context.proceed();
    } catch (RuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

}
