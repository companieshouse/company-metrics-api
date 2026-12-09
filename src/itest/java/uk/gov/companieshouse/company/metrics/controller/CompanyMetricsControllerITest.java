package uk.gov.companieshouse.company.metrics.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;
import uk.gov.companieshouse.api.metrics.MetricsApi;
import uk.gov.companieshouse.company.metrics.AbstractIntegrationTest;
import uk.gov.companieshouse.company.metrics.model.CompanyMetricsDocument;
import uk.gov.companieshouse.company.metrics.model.TestData;
import uk.gov.companieshouse.company.metrics.model.Updated;
import uk.gov.companieshouse.company.metrics.service.CompanyMetricsService;
import uk.gov.companieshouse.company.metrics.steps.ITestUtil;

class CompanyMetricsControllerITest extends AbstractIntegrationTest {

    private static final String MOCK_COMPANY_NUMBER = "12345678";
    private static final String COMPANY_URL = String.format("/company/%s/metrics", MOCK_COMPANY_NUMBER);

    @MockitoBean
    private CompanyMetricsService companyMetricsService;

    @Autowired
    private RestTestClient restTestClient;

    private TestData testData;

    private final ITestUtil iTestUtil = new ITestUtil();

    @BeforeEach
    void setUp() {
        testData = new TestData();
    }

    @Test
    @DisplayName("Retrieve company metrics for a given company number")
    void getCompanyMetrics() throws Exception {

        MetricsApi metricsApi = testData.
                createMetricsApi("source-metrics-body-1.json");

        Updated updated = testData.
                createUpdated("source-metrics-updated-body-1.json");

        CompanyMetricsDocument companyMetricsDocument = new CompanyMetricsDocument(metricsApi, updated);

        when(companyMetricsService.getMetrics(MOCK_COMPANY_NUMBER)).thenReturn(Optional.of(companyMetricsDocument));

        EntityExchangeResult<MetricsApi> result = getCompanyMetricsResult();
        assertThat(result.getStatus()).isEqualTo(HttpStatus.OK);
        assertThat(result.getResponseBody()).usingRecursiveComparison()
                .isEqualTo(companyMetricsDocument.getCompanyMetrics());
    }

    @Test
    @DisplayName(
            "Given a company number with no matching company metrics return a NOT FOUND response")
    void getCompanyMetricsNotFound() {
        when(companyMetricsService.getMetrics(MOCK_COMPANY_NUMBER)).thenReturn(Optional.empty());

        EntityExchangeResult<MetricsApi> result = getCompanyMetricsResult();
        assertThat(result.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getResponseBody()).isNull();
    }

    @Test
    @DisplayName("When calling get company metrics - returns a 500 INTERNAL SERVER ERROR")
    void getCompanyMetricsInternalServerError() {
        when(companyMetricsService.getMetrics(any())).thenThrow(RuntimeException.class);
        EntityExchangeResult<MetricsApi> result = getCompanyMetricsResult();

        assertThat(result.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private EntityExchangeResult<MetricsApi> getCompanyMetricsResult() {
        return restTestClient.get().uri(COMPANY_URL)
                .headers(h -> h.addAll(iTestUtil.populateHttpHeaders("1234567")))
                .exchange()
                .returnResult(MetricsApi.class);
    }
}