package de.schulung.tickets.shared.interceptors;

import jakarta.enterprise.util.Nonbinding;
import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Fires an event after the method has returned. The event is
 * created from the result: the event type needs a public
 * constructor that takes the return type of the method.
 * If the method throws, no event is fired.
 */
@InterceptorBinding
@Inherited
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface FireEvent {

  /**
   * The type of the event.
   */
  @Nonbinding
  Class<?> value();

}
