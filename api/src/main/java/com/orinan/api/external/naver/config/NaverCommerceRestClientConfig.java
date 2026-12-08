package com.orinan.api.external.naver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class NaverCommerceRestClientConfig {

    @Bean
    public RestClient naverCommerceRestClient(RestClient.Builder builder) {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(15));
        var json = new JacksonJsonHttpMessageConverter(JsonMapper.builder().build());
        return builder.requestFactory(factory)
                .baseUrl("https://api.commerce.naver.com/external")
                .configureMessageConverters(converters -> converters.registerDefaults().withJsonConverter(json))
                .build();
    }
}
