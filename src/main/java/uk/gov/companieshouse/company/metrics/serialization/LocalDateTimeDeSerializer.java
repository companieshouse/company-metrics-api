package uk.gov.companieshouse.company.metrics.serialization;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import uk.gov.companieshouse.company.metrics.logging.DataMapHolder;
import uk.gov.companieshouse.logging.Logger;
import uk.gov.companieshouse.logging.LoggerFactory;

public class LocalDateTimeDeSerializer extends ValueDeserializer<LocalDateTime> {

    public static final String APPLICATION_NAME_SPACE = "company-metrics-api";

    private static final Logger LOGGER = LoggerFactory.getLogger(APPLICATION_NAME_SPACE);

    @Override
    public LocalDateTime deserialize(JsonParser jsonParser, DeserializationContext
            deserializationContext) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter
                .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        try {
            JsonNode jsonNode = jsonParser.readValueAsTree();
            return jsonNode.get("$date") == null ? LocalDateTime.parse(jsonNode.stringValue(),
                    dateTimeFormatter) :
                    LocalDateTime.parse(jsonNode.get("$date").stringValue(), dateTimeFormatter);

        } catch (Exception exception) {
            LOGGER.error("LocalDateTime Deserialization failed.", exception,
                    DataMapHolder.getLogMap());
            throw new RuntimeException("Failed while deserializing "
                    + "date value for json node.", exception);
        }
    }
}
