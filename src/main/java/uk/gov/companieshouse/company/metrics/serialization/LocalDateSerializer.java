package uk.gov.companieshouse.company.metrics.serialization;

import java.time.LocalDate;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import uk.gov.companieshouse.company.metrics.util.DateTimeFormatter;

public class LocalDateSerializer extends ValueSerializer<LocalDate> {

    @Override
    public void serialize(LocalDate localDate, JsonGenerator jsonGenerator,
            SerializationContext serializerProvider) {
        if (localDate == null) {
            jsonGenerator.writeNull();
        } else {
            String format = DateTimeFormatter.format(localDate);
            jsonGenerator.writeRawValue("ISODate(\"" + format + "\")");
        }
    }
}
