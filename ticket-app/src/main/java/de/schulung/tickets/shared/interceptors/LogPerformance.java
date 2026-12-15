package de.schulung.tickets.shared.interceptors;

import jakarta.enterprise.util.Nonbinding;
import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.logging.Level;

/**
 * Measures how long a method takes and logs it. On a class, it applies to every method.
 * On a method, it overrides the one on the class - for example with another level:
 * {@code @LogPerformance(level = LogLevel.WARNING, message = "{1} needed {2} ms")}.
 */
@InterceptorBinding
@Inherited
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LogPerformance {

  // @Nonbinding: the attributes only configure the
  // interceptor. Without it, every combination of values
  // would be a binding of its own - and the interceptor,
  // bound to @LogPerformance with the defaults, would no
  // longer apply to @LogPerformance(level = WARNING).

  /**
   * The level to log with.
   */
  @Nonbinding
  LogLevel level() default LogLevel.INFO;

  /**
   * The message, with the placeholders {0} (class),
   * {1} (method) and {2} (milliseconds).
   */
  @Nonbinding
  String message() default "{0}.{1} took {2} ms";

  /**
   * The levels of java.util.logging. An attribute cannot
   * have the type Level: annotations only allow primitives,
   * String, Class, enums, annotations and arrays of them.
   */
  enum LogLevel {
    SEVERE(Level.SEVERE),
    WARNING(Level.WARNING),
    INFO(Level.INFO),
    CONFIG(Level.CONFIG),
    FINE(Level.FINE),
    FINER(Level.FINER),
    FINEST(Level.FINEST);

    private final Level level;

    LogLevel(Level level) {
      this.level = level;
    }

    public Level toLevel() {
      return level;
    }
  }
}
