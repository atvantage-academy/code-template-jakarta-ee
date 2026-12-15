package de.schulung.tickets.shared.idempotency;

import jakarta.enterprise.util.Nonbinding;
import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method that a caller may repeat with the same
 * idempotency key: the IdempotencyInterceptor runs it only
 * once and answers a repetition with the recorded result.
 * The key comes from the IdempotencyKeyHolder; the method
 * itself does not need to know it.
 */
@InterceptorBinding
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {

  /**
   * The operation the key belongs to, such as
   * {@code "create-ticket"}. A key is unique only together
   * with its operation: a client may use the same key for
   * two different operations without one answering the
   * other. Operation and key are stored together and form
   * the primary key.
   * <p>
   * Without a value, the name of the method is used. Give it
   * explicitly anyway - strongly recommended: renaming the
   * method would otherwise invalidate every stored key, and
   * two methods of the same name in different classes would
   * share their keys.
   * <p>
   * {@code @Nonbinding}, like {@code required}.
   */
  @Nonbinding
  String operation() default "";

  /**
   * Whether a call must carry a key. By default it must:
   * without one, the interceptor throws an
   * IdempotencyKeyException (MISSING) - the REST boundary
   * answers 400, as the IETF draft says for an operation
   * that requires the key. A method that also accepts calls
   * without a key says so explicitly with
   * {@code required = false} - then such a call runs without
   * idempotency.
   * <p>
   * {@code @Nonbinding}: otherwise CDI would bind the
   * interceptor only to methods with exactly the value of
   * the interceptor class - with this one, it binds to
   * {@code @Idempotent} whatever the value.
   */
  @Nonbinding
  boolean required() default true;

}
