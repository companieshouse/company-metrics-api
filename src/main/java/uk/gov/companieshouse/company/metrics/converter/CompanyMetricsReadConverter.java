package uk.gov.companieshouse.company.metrics.converter;

import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.companieshouse.api.metrics.MetricsApi;

@ReadingConverter
public class CompanyMetricsReadConverter implements Converter<Document, MetricsApi> {

    private final JsonMapper jsonMapper;

    public CompanyMetricsReadConverter(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public MetricsApi convert(Document source) {
        try {
            // Use a custom converter for the ISO datetime stamps
            return jsonMapper.readValue(source.toJson(), MetricsApi.class);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
