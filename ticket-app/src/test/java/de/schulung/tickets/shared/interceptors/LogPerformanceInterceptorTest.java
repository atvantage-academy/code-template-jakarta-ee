package de.schulung.tickets.shared.interceptors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.AddEnabledInterceptors;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the interceptor with a real CDI container (Weld) in the test JVM - without Liberty.
 * A small bean in the test carries the annotation, so the test does not depend on the app.
 */
@EnableAutoWeld
@AddBeanClasses(LogPerformanceInterceptorTest.SampleBean.class)
@AddEnabledInterceptors(LogPerformanceInterceptor.class)
class LogPerformanceInterceptorTest {

  @ApplicationScoped
  @LogPerformance
  static class SampleBean {
    String work() {
      return "done";
    }
  }

  @Inject
  SampleBean bean;

  private final List<LogRecord> records = new ArrayList<>();
  private final Logger logger = Logger.getLogger(SampleBean.class.getName());
  private final Handler handler = new Handler() {
    @Override
    public void publish(LogRecord record) {
      records.add(record);
    }

    @Override
    public void flush() {
    }

    @Override
    public void close() {
    }
  };

  @BeforeEach
  void captureLog() {
    logger.addHandler(handler);
  }

  @AfterEach
  void releaseLog() {
    logger.removeHandler(handler);
  }

  @Test
  void callIsLoggedWithMethodName() {
    String result = bean.work();

    assertEquals("done", result); // the interceptor passes the result through
    assertEquals(1, records.size());
    Object[] parameters = records.getFirst().getParameters();
    assertEquals("SampleBean", parameters[0]);
    assertEquals("work", parameters[1]);
  }
}
