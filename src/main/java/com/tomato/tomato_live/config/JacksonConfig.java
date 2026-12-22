
package com.tomato.tomato_live.config;

import com.tomato.tomato_live.common.util.DateTimeUtil;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfig {

    @Bean
    public SimpleModule istTimestampModule() {

        SimpleModule module =
                new SimpleModule("ISTTimestampModule");

        module.addSerializer(
                Instant.class,
                new ValueSerializer<Instant>() {

                    @Override
                    public void serialize(
                            Instant value,
                            JsonGenerator generator,
                            SerializationContext context) {

                        generator.writeString(
                                DateTimeUtil.toIST(value)
                                        .format(
                                            DateTimeFormatter
                                                .ISO_OFFSET_DATE_TIME
                                        )
                        );
                    }
                }
        );

        return module;
    }
}
