package com.project.smart_wallet.config.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    private static final String COINGECKO_API_URL = "https://api.coingecko.com/api/v3";

    private static final String BRAPI_API_URL = "https://brapi.dev/api/v2";

    private final String brapiApiKey;

    public RestClientConfig(@Value("${BRAPI_STOCK_API_KEY}") String brapiApiKey) {
        this.brapiApiKey = brapiApiKey;
    }

    @Bean
    public RestClient coingeckoRestClient(RestClient.Builder restClientBuilder) {
        return RestClient.builder().baseUrl(COINGECKO_API_URL).build();
    }

    @Bean
    public RestClient brapiRestClient(RestClient.Builder restClientBuilder) {
        return RestClient.builder()
                .baseUrl(BRAPI_API_URL)
                .defaultHeader("Authorization", "Bearer " + brapiApiKey)
                .build();
    }
}
