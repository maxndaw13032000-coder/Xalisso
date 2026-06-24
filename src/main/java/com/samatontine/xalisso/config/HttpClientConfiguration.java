package com.samatontine.xalisso.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class HttpClientConfiguration {

    public HttpClientConfiguration() {
        // Configure the HTTP client here, if needed
    }

    @Bean
    public RestTemplate restTemplate() {
        // Create a RestTemplate with a custom request factory that uses HttpClient
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();

        factory.setConnectionRequestTimeout(5000); // Set connection timeout (in milliseconds)
        factory.setReadTimeout(5000); // Set read timeout (in milliseconds)

        return new RestTemplate(factory);
    }
}
