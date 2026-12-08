package uk.gov.companieshouse.company.metrics.converter;

import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.companieshouse.api.registers.CompanyRegister;

@ReadingConverter
public class RegistersReadConverter implements Converter<Document, CompanyRegister> {

    private final JsonMapper jsonMapper;

    public RegistersReadConverter(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public CompanyRegister convert(Document source) {
        try {
            // Use a custom converter for the ISO datetime stamps
            return jsonMapper.readValue(source.toJson(), CompanyRegister.class);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
