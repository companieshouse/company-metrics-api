package uk.gov.companieshouse.company.metrics.serialization;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.node.JsonNodeType;
import uk.gov.companieshouse.company.metrics.util.DateTimeFormatter;

public class LocalDateDeSerializer extends ValueDeserializer<LocalDate> {

    @Override
    public LocalDate deserialize(JsonParser jsonParser,
            DeserializationContext deserializationContext) {
        JsonNode jsonNode = jsonParser.readValueAsTree();
        try {
            var dateJsonNode = jsonNode.get("$date");
            if (dateJsonNode == null) {
                return DateTimeFormatter.parse(jsonNode.stringValue());
            } else if (dateJsonNode.getNodeType() == JsonNodeType.STRING) {
                var dateStr = dateJsonNode.stringValue();
                return DateTimeFormatter.parse(dateStr);
            } else {
                var longDate = dateJsonNode.get("$numberLong").asLong();
                var dateStr = Instant.ofEpochMilli(new Date(longDate).getTime()).toString();
                return DateTimeFormatter.parse(dateStr);
            }
        } catch (Exception ex) {
            throw new RuntimeException(String.format("Failed while deserializing "
                    + "date value for json node: %s", jsonNode), ex);
        }
    }
}
