package uk.gov.companieshouse.company.metrics.serialization;

import org.apache.commons.lang3.StringUtils;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class NonBlankStringSerializer extends ValueSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator jsonGenerator,
            SerializationContext serializerProvider) {
        if (isEmpty(serializerProvider, value)) {
            jsonGenerator.writeNull();
        } else {
            jsonGenerator.writeString(value);
        }
    }

    @Override
    public boolean isEmpty(SerializationContext provider, String value) {
        return StringUtils.isBlank(value);
    }
}
