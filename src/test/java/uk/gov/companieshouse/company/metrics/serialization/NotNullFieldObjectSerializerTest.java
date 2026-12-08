package uk.gov.companieshouse.company.metrics.serialization;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.companieshouse.api.charges.ScottishAlterationsApi;

@ExtendWith(MockitoExtension.class)
class NotNullFieldObjectSerializerTest {

    @Mock
    private SerializationContext serializerProvider;
    @Mock
    private JsonGenerator jsonGenerator;

    private NotNullFieldObjectSerializer apiSerializer;

    @BeforeEach
    void setUp() {
        apiSerializer = new NotNullFieldObjectSerializer(JsonMapper.builder().build());
    }

    @Test
    void testSerialiseScottishAlterationsApiObject() throws IOException {
        ScottishAlterationsApi alterationsApi = new ScottishAlterationsApi();
        alterationsApi.setDescription("test");
        apiSerializer.serialize(alterationsApi, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeRawValue("{\"description\":\"test\"}");
    }

    @Test
    void testEmptyScottishAlterationsApiObject() {
        ScottishAlterationsApi alterationsApi = new ScottishAlterationsApi();

        assertTrue(apiSerializer.isEmpty(serializerProvider, alterationsApi));
        assertTrue(apiSerializer.isEmpty(serializerProvider, null));
    }

    @Test
    void testNonEmptyScottishAlterationsApiObject() {
        ScottishAlterationsApi alterationsApi = new ScottishAlterationsApi();
        alterationsApi.setDescription("some description");
        alterationsApi.setHasAlterationsToProhibitions(true);

        assertFalse(apiSerializer.isEmpty(serializerProvider, alterationsApi));
    }

}