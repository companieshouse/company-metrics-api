package uk.gov.companieshouse.company.metrics.serialization;

import static org.mockito.Mockito.verify;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;

@ExtendWith(MockitoExtension.class)
class NonBlankStringSerializerTest {

    @Mock
    private SerializationContext serializerProvider;
    @Mock
    private JsonGenerator jsonGenerator;

    private NonBlankStringSerializer stringSerializer;

    @BeforeEach
    void setUp() {
        stringSerializer = new NonBlankStringSerializer();
    }

    @Test
    void testSerialiseNonBlankValue() throws IOException {
        stringSerializer.serialize("test", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeString("test");
    }

    @Test
    void testSerialiseBlankValue() throws IOException {
        stringSerializer.serialize("   ", jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeNull();
    }

    @Test
    void testSerialiseNullValue() throws IOException {
        stringSerializer.serialize(null, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeNull();
    }
}