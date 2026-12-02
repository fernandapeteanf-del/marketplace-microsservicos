package com.marketplace.agendamentos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient profissionaisRestClient(@Value("${profissionais.base-url}") String baseUrl,
                                              @Value("${profissionais.timeout-ms:2000}") long timeoutMs) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeoutMs)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    /** Relógio injetável: permite testar regras que dependem da data/hora atual. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
