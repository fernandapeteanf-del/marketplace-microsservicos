package com.marketplace.avaliacoes.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient agendamentosRestClient(@Value("${agendamentos.base-url}") String baseUrl,
                                             @Value("${agendamentos.timeout-ms:2000}") long timeoutMs) {
        return criar(baseUrl, timeoutMs);
    }

    @Bean
    public RestClient profissionaisRestClient(@Value("${profissionais.base-url}") String baseUrl,
                                              @Value("${profissionais.timeout-ms:2000}") long timeoutMs) {
        return criar(baseUrl, timeoutMs);
    }

    /** Usa o HttpClient do JDK porque o cliente padrão (HttpURLConnection) não suporta o método PATCH. */
    private static RestClient criar(String baseUrl, long timeoutMs) {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(timeoutMs)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
