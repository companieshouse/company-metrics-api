package uk.gov.companieshouse.company.metrics.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class OpenTelemetryAppenderInitializerTest {

    private final OpenTelemetry openTelemetry = OpenTelemetry.noop();
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withBean(OpenTelemetry.class, () -> openTelemetry)
            .withUserConfiguration(OpenTelemetryAppenderInitializer.class);

    @Test
    void shouldNotInstallAppenderByDefaultOrWhenDisabled() {
        try (MockedStatic<OpenTelemetryAppender> appender = mockStatic(OpenTelemetryAppender.class)) {
            contextRunner.run(context ->
                    assertThat(context).doesNotHaveBean(OpenTelemetryAppenderInitializer.class));
            contextRunner.withPropertyValues("management.opentelemetry.enabled=false").run(context ->
                    assertThat(context).doesNotHaveBean(OpenTelemetryAppenderInitializer.class));
            appender.verifyNoInteractions();
        }
    }

    @Test
    void shouldInstallAppenderWithSpringOpenTelemetryWhenEnabled() {
        try (MockedStatic<OpenTelemetryAppender> appender = mockStatic(OpenTelemetryAppender.class)) {
            contextRunner.withPropertyValues("management.opentelemetry.enabled=true").run(context -> {
                assertThat(context).hasSingleBean(OpenTelemetryAppenderInitializer.class);
                appender.verify(() -> OpenTelemetryAppender.install(openTelemetry));
            });
        }
    }
}
