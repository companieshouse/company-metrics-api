package uk.gov.companieshouse.company.metrics.serialization;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Arrays;
import org.apache.commons.lang3.ObjectUtils;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.json.JsonMapper;

public class NotNullFieldObjectSerializer extends ValueSerializer<Object> {

    private final JsonMapper jsonMapper;

    public NotNullFieldObjectSerializer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper.rebuild()
                .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_EMPTY))
                .build();
    }

    @Override
    public void serialize(Object value, JsonGenerator jsonGenerator,
            SerializationContext serializerProvider) {
        if (isEmpty(serializerProvider, value)) {
            jsonGenerator.writeNull();
        } else {
            jsonGenerator.writeRawValue(jsonMapper.writeValueAsString(value));
        }
    }

    @Override
    public boolean isEmpty(SerializationContext provider, Object value) {
        return !isAnyFieldValueNotNull(value);
    }

    private boolean isAnyFieldValueNotNull(Object value) {
        if (value == null) {
            return false;
        }

        return ObjectUtils.anyNotNull(Arrays.stream(value.getClass().getDeclaredFields())
                .filter(field -> !field.isSynthetic())
                .map(field -> {
                    try {
                        field.setAccessible(true);
                        return field.get(value);
                    } catch (IllegalAccessException ex) {
                        throw new RuntimeException(ex);
                    }
                }).toArray(Object[]::new));
    }

}
