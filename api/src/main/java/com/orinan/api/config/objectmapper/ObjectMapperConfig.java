package com.orinan.api.config.objectmapper;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.PropertyNamingStrategies;

@Configuration
public class ObjectMapperConfig {

    @Bean
    public JsonMapperBuilderCustomizer snakeCaseCustomizer() {
        return builder -> builder.propertyNamingStrategy(
                PropertyNamingStrategies.SNAKE_CASE
        );
    }
}
