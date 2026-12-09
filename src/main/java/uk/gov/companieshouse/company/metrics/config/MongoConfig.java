package uk.gov.companieshouse.company.metrics.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import uk.gov.companieshouse.api.charges.ScottishAlterationsApi;
import uk.gov.companieshouse.api.charges.TransactionsLinks;
import uk.gov.companieshouse.company.metrics.converter.CompanyMetricsReadConverter;
import uk.gov.companieshouse.company.metrics.converter.CompanyMetricsWriteConverter;
import uk.gov.companieshouse.company.metrics.converter.EnumConverters;
import uk.gov.companieshouse.company.metrics.converter.OffsetDateTimeReadConverter;
import uk.gov.companieshouse.company.metrics.converter.OffsetDateTimeWriteConverter;
import uk.gov.companieshouse.company.metrics.converter.RegistersReadConverter;
import uk.gov.companieshouse.company.metrics.serialization.LocalDateDeSerializer;
import uk.gov.companieshouse.company.metrics.serialization.LocalDateSerializer;
import uk.gov.companieshouse.company.metrics.serialization.LocalDateTimeDeSerializer;
import uk.gov.companieshouse.company.metrics.serialization.LocalDateTimeSerializer;
import uk.gov.companieshouse.company.metrics.serialization.NonBlankStringSerializer;
import uk.gov.companieshouse.company.metrics.serialization.NotNullFieldObjectSerializer;
import uk.gov.companieshouse.company.metrics.serialization.OffsetDateTimeDeSerializer;
import uk.gov.companieshouse.company.metrics.serialization.OffsetDateTimeSerializer;

public class MongoConfig {

    /**
     * Custom mongo Conversions.
     */
    @Bean
    public MongoCustomConversions mongoCustomConversions(JsonMapper jsonMapper) {

        JsonMapper mongoJsonMapper = mongoJsonMapper(jsonMapper);
        return new MongoCustomConversions(List.of(new CompanyMetricsReadConverter(mongoJsonMapper),
                new RegistersReadConverter(mongoJsonMapper),
                new EnumConverters.StringToEnum(),
                new EnumConverters.EnumToString(),
                new CompanyMetricsWriteConverter(mongoJsonMapper), new OffsetDateTimeReadConverter(),
                new OffsetDateTimeWriteConverter()));
    }

    /**
     * This method takes in custom conversions and created MongoConverter, so that MongoConverter can be passed onto
     * MongoTemplate.
     *
     * @param factory MongoDatabaseFactory
     * @return MongoConverter
     */
    protected MongoConverter getMongoConverter(ApplicationContext applicationContext,
            MongoDatabaseFactory factory) {
        DbRefResolver dbRefResolver = new DefaultDbRefResolver(factory);
        MongoCustomConversions conversions = applicationContext.getBean(MongoCustomConversions.class);
        MongoMappingContext mappingContext = new MongoMappingContext();
        mappingContext.setSimpleTypeHolder(conversions.getSimpleTypeHolder());
        mappingContext.setApplicationContext(applicationContext);
        mappingContext.afterPropertiesSet();

        MappingMongoConverter converter = new MappingMongoConverter(dbRefResolver, mappingContext);
        converter.setCustomConversions(conversions);
        converter.afterPropertiesSet();
        return converter;
    }

    /**
     * Custom JSON mapper with custom settings.
     */
    private JsonMapper mongoJsonMapper(JsonMapper jsonMapper) {
        SimpleModule module = new SimpleModule();
        module.addSerializer(LocalDate.class, new LocalDateSerializer());
        module.addDeserializer(LocalDate.class, new LocalDateDeSerializer());
        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer());
        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeSerializer());
        module.addSerializer(String.class, new NonBlankStringSerializer());
        module.addSerializer(ScottishAlterationsApi.class, new NotNullFieldObjectSerializer(jsonMapper));
        module.addSerializer(TransactionsLinks.class, new NotNullFieldObjectSerializer(jsonMapper));
        module.addSerializer(OffsetDateTime.class, new OffsetDateTimeSerializer());
        module.addDeserializer(OffsetDateTime.class, new OffsetDateTimeDeSerializer());
        // BSON date serializers must not leak into the HTTP mapper.
        return jsonMapper.rebuild()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .changeDefaultPropertyInclusion(inclusion -> inclusion.withValueInclusion(JsonInclude.Include.NON_NULL))
                .addModule(module)
                .build();
    }
}
