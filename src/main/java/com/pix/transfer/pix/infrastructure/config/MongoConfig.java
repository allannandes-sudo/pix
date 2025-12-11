package com.pix.transfer.pix.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.Arrays;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(Arrays.asList(
                new OffsetDateTimeToDateConverter(),
                new DateToOffsetDateTimeConverter()
        ));
    }

    // Conversor para gravar OffsetDateTime como java.util.Date (BSON Date)
    static class OffsetDateTimeToDateConverter implements Converter<java.time.OffsetDateTime, java.util.Date> {
        @Override
        public java.util.Date convert(java.time.OffsetDateTime source) {
            return source == null ? null : java.util.Date.from(source.toInstant());
        }
    }

    // Conversor para ler java.util.Date (BSON Date) como OffsetDateTime (UTC)
    static class DateToOffsetDateTimeConverter implements Converter<java.util.Date, java.time.OffsetDateTime> {
        @Override
        public java.time.OffsetDateTime convert(java.util.Date source) {
            return source == null ? null : java.time.OffsetDateTime.ofInstant(source.toInstant(), java.time.ZoneOffset.UTC);
        }
    }
}