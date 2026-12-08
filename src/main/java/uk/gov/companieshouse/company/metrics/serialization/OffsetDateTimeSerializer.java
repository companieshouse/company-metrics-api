package uk.gov.companieshouse.company.metrics.serialization;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class OffsetDateTimeSerializer extends ValueSerializer<OffsetDateTime> {

    @Override
    public void serialize(OffsetDateTime offsetDateTime, JsonGenerator jsonGenerator,
            SerializationContext serializerProvider) {
        if (offsetDateTime == null) {
            jsonGenerator.writeNull();
        } else {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter
                    .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            String format = offsetDateTime.format(dateTimeFormatter);
            jsonGenerator.writeRawValue("ISODate(\"" + format + "\")");

        }
    }
}
