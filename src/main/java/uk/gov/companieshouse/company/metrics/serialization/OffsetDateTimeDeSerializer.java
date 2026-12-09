package uk.gov.companieshouse.company.metrics.serialization;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import uk.gov.companieshouse.company.metrics.logging.DataMapHolder;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;


public class OffsetDateTimeDeSerializer extends ValueDeserializer<OffsetDateTime> {

    public static final String APPLICATION_NAME_SPACE = "company-profile-api";

    private static final Logger LOGGER = LoggerFactory.getLogger(APPLICATION_NAME_SPACE);

    @Override
    public OffsetDateTime deserialize(JsonParser jsonParser, DeserializationContext
            deserializationContext) {
        try {
            JsonNode jsonNode = jsonParser.readValueAsTree();
            return OffsetDateTime.parse(jsonNode.get("$date")
                    .stringValue(), DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (Exception exception) {
            LOGGER.error("OffsetDateTime Deserialization failed.", exception,
                    DataMapHolder.getLogMap());
            throw new RuntimeException("Failed while deserializing "
                    + "date value for json node.", exception);
        }
    }
}
