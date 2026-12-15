package de.schulung.tickets.testing;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.function.Supplier;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Captures what the code under test logs with
 * java.util.logging - in the same JVM only. Before each
 * test, the extension adds a handler to the root logger and
 * removes it afterwards; the test gets the messages as a
 * parameter of type CapturedOutput, one per line, each
 * with its level in front ("WARNING: ..."), as the
 * console shows it.
 *
 * <p>Not System.out: the ConsoleHandler of
 * java.util.logging writes to System.err and keeps the
 * stream it found when it was created. Redirecting
 * System.out or System.err in a test would catch nothing.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.METHOD,
    ElementType.TYPE
})
@ExtendWith(CaptureOutput.OutputCaptureExtension.class)
public @interface CaptureOutput {

  // The messages logged so far, read anew on each access.
  record CapturedOutput(Supplier<String> output)
      implements CharSequence {

    @Override
    public int length() {
      return output.get().length();
    }

    @Override
    public char charAt(int index) {
      return output.get().charAt(index);
    }

    @Override
    public CharSequence subSequence(int start, int end) {
      return output.get().subSequence(start, end);
    }

    @Override
    public String toString() {
      return output.get();
    }
  }

  class OutputCaptureExtension implements
      BeforeEachCallback,
      AfterEachCallback,
      ParameterResolver {

    // Fills in the parameters of a message, like a handler
    // of java.util.logging does.
    private static final Formatter FORMATTER =
        new SimpleFormatter();

    private Handler handler;
    private CapturedOutput capturedOutput;

    @Override
    public void beforeEach(ExtensionContext context) {
      StringBuffer messages = new StringBuffer();
      handler = new Handler() {

        @Override
        public void publish(LogRecord logRecord) {
          messages
              .append(logRecord.getLevel().getName())
              .append(": ")
              .append(FORMATTER.formatMessage(logRecord))
              .append(System.lineSeparator());
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
      };
      capturedOutput =
          new CapturedOutput(messages::toString);
      Logger
          .getLogger("")
          .addHandler(handler);
    }

    @Override
    public void afterEach(ExtensionContext context) {
      Logger
          .getLogger("")
          .removeHandler(handler);
      handler = null;
      capturedOutput = null;
    }

    @Override
    public boolean supportsParameter(
        ParameterContext parameterContext,
        ExtensionContext context) {
      return parameterContext
          .getParameter()
          .getType()
          .equals(CapturedOutput.class);
    }

    @Override
    public Object resolveParameter(
        ParameterContext parameterContext,
        ExtensionContext context) {
      return capturedOutput;
    }

  }

}
