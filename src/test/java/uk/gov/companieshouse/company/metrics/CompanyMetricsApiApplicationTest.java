package uk.gov.companieshouse.company.metrics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.companieshouse.api.metrics.MetricsRecalculateApi;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "management.opentelemetry.enabled=true")
class CompanyMetricsApiApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private Environment environment;

    @Test
    void shouldUseConfiguredHttpJsonMapperWithoutBsonSerializers() {
        assertThat(jsonMapper.writeValueAsString(new MetricsRecalculateApi()))
                .doesNotContain(":null");
        assertThat(jsonMapper.writeValueAsString(LocalDate.of(2026, 1, 2)))
                .isEqualTo("\"2026-01-02\"");
    }

    @Test
    void shouldLoadRealTelemetryProperties() {
        assertThat(environment.getRequiredProperty("management.opentelemetry.logging.export.otlp.endpoint"))
                .endsWith("/v1/logs");
        assertThat(environment.getRequiredProperty("management.opentelemetry.tracing.export.otlp.endpoint"))
                .endsWith("/v1/traces");
        assertThat(environment.getRequiredProperty("management.otlp.metrics.export.url"))
                .endsWith("/v1/metrics");
    }

    @Test
    void shouldStartApplication() {
        // Pass --server.port=0 to the main() call so the second application also uses an available port
        Executable executable = () -> CompanyMetricsApiApplication.main(new String[] {"--server.port=0"});
        assertDoesNotThrow(executable);
    }

    @Test
    void shouldReturn200FromGetHealthEndpoint() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get("/healthcheck"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string("{\"status\":\"UP\"}"));
    }
}
