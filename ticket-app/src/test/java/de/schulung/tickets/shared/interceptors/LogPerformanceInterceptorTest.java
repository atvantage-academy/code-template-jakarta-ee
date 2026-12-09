package de.schulung.tickets.shared.interceptors;

import de.schulung.tickets.shared.interceptors.LogPerformance.LogLevel;
import de.schulung.tickets.testing.CaptureOutput;
import de.schulung.tickets.testing.CaptureOutput.CapturedOutput;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.weld.junit5.ExplicitParamInjection;
import org.jboss.weld.junit5.auto.AddBeanClasses;
import org.jboss.weld.junit5.auto.AddEnabledInterceptors;
import org.jboss.weld.junit5.auto.EnableAutoWeld;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the interceptor with a real CDI container (Weld) in the test JVM - without Liberty.
 * A small bean in the test carries the annotation, so the test does not depend on the app.
 * CaptureOutput collects what is logged meanwhile.
 */
@EnableAutoWeld
@AddBeanClasses(LogPerformanceInterceptorTest.SampleBean.class)
@AddEnabledInterceptors(LogPerformanceInterceptor.class)
@CaptureOutput
// Weld must not resolve CapturedOutput; that is up to CaptureOutput.
@ExplicitParamInjection
class LogPerformanceInterceptorTest {

  @ApplicationScoped
  @LogPerformance
  static class SampleBean {
    String work() {
      return "done";
    }

    // Overrides the annotation on the class.
    @LogPerformance(
        level = LogLevel.WARNING,
        message = "{1} needed {2} ms"
    )
    String slowWork() {
      return "done";
    }
  }

  @Inject
  SampleBean bean;

  @Test
  void callIsLoggedWithMethodName(CapturedOutput output) {
    String result = bean.work();

    assertThat(result)
        .isEqualTo("done"); // the interceptor passes the result through
    assertThat(output)
        .contains("SampleBean.work took");
  }

  @Test
  void withoutAttributesTheDefaultsApply(CapturedOutput output) {
    bean.work();

    assertThat(output.toString())
        .containsPattern("INFO: SampleBean\\.work took \\d+ ms");
  }

  @Test
  void levelAndMessageComeFromTheMethod(CapturedOutput output) {
    bean.slowWork();

    // the placeholders are filled in
    assertThat(output.toString())
        .containsPattern("WARNING: slowWork needed \\d+ ms")
        .doesNotContain("slowWork took");
  }
}
