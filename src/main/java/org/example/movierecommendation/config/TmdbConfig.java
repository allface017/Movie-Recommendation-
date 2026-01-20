package org.example.movierecommendation.config; // ← ここを修正

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "tmdb")
public class TmdbConfig {

    private Api api = new Api();
    private String baseUrl;
    private String imageBaseUrl;
    private String language;

    @Data
    public static class Api {
        private String accessToken;
    }
}