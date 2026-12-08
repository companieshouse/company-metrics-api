package uk.gov.companieshouse.company.metrics.converter;

import com.mongodb.BasicDBObject;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.companieshouse.api.metrics.MetricsApi;

@WritingConverter
public class CompanyMetricsWriteConverter implements
        Converter<MetricsApi, BasicDBObject> {

    private final JsonMapper objectMapper;

    public CompanyMetricsWriteConverter(JsonMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Write convertor.
     *
     * @param source source Document.
     * @return CompanyMetrics BSON object.
     */
    @Override
    public BasicDBObject convert(MetricsApi source) {
        try {
            return BasicDBObject.parse(objectMapper.writeValueAsString(source));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

}
