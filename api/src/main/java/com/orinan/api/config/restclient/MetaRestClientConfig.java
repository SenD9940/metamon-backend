package com.orinan.api.config.restclient;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Configuration
public class MetaRestClientConfig {

    @Bean
    public RestClient metaRestClient(RestClient.Builder builder) {

        JsonMapper mapper = JsonMapper.builder()
                .findAndAddModules()
                .propertyNamingStrategy(
                        PropertyNamingStrategies.SNAKE_CASE
                )
                .build();

        JacksonJsonHttpMessageConverter converter =
                new JacksonJsonHttpMessageConverter(mapper);

        // Meta API가 text/javascript로 반환하는 JSON도 처리
        converter.setSupportedMediaTypes(List.of(
                MediaType.APPLICATION_JSON,
                MediaType.parseMediaType("application/*+json"),
                MediaType.parseMediaType("text/javascript")
        ));

        return builder
                .baseUrl("https://graph.facebook.com")
                .defaultHeader("Accept", "application/json")
                .configureMessageConverters(converters ->
                        converters
                                .registerDefaults()
                                .withJsonConverter(converter)
                )
                .build();
    }
}

