package de.schulung.tickets.shared.interceptors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.AddEnabledInterceptors;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the interceptor with a real CDI container (Weld) in the test
 * JVM - without server. A small bean, an event and an observer in the
 * test, so the test does not depend on the app.
 */
@EnableAutoWeld
@AddBeanClasses({
    FireEventInterceptorTest.SampleBean.class,
    FireEventInterceptorTest.EventRecorder.class
})
@AddEnabledInterceptors(FireEventInterceptor.class)
class FireEventInterceptorTest {

  public record SampleEvent(String value) {
  }

  @ApplicationScoped
  static class SampleBean {

    @FireEvent(SampleEvent.class)
    String work(String input) {
      return input.toUpperCase();
    }

    @FireEvent(SampleEvent.class)
    String fail() {
      throw new IllegalStateException("failed");
    }

  }

  @ApplicationScoped
  static class EventRecorder {

    private final List<SampleEvent> events = new ArrayList<>();

    void record(@Observes SampleEvent event) {
      events.add(event);
    }

    List<SampleEvent> events() {
      return events;
    }

  }

  @Inject
  SampleBean bean;

  @Inject
  EventRecorder recorder;

  @Test
  void eventIsFiredWithTheResult() {
    String result = bean.work("done");

    assertThat(result)
        .isEqualTo("DONE");
    assertThat(recorder.events())
        .containsExactly(new SampleEvent("DONE"));
  }

  @Test
  void noEventIfTheMethodThrows() {
    assertThatThrownBy(bean::fail)
        .isInstanceOf(IllegalStateException.class);
    assertThat(recorder.events())
        .isEmpty();
  }

}
