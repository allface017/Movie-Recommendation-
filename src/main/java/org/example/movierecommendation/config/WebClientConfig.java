package org.example.movierecommendation.config;


import org.example.movierecommendation.config.TmdbConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient tmdbWebClient(WebClient.Builder builder, TmdbConfig tmdbConfig) {
        return builder
                .baseUrl(tmdbConfig.getBaseUrl()) // ベースURL (https://api.themoviedb.org/3)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                // ★ここがポイント: Bearer Token認証を全リクエストに適用
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + tmdbConfig.getApi().getAccessToken())
                .build();
    }
}