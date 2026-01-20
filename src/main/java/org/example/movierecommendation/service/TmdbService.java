package org.example.movierecommendation.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.util.UriComponentsBuilder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TmdbService {

    @Value("${tmdb.api.key}") // application.propertiesにキーを記述
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "https://api.themoviedb.org/3";

    public List<Map<String, Object>> searchMovies(String query) {
        // URLの組み立て
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/search/movie")
                .queryParam("api_key", apiKey)
                .queryParam("query", query)
                .queryParam("language", "ja-JP") // 日本語で取得
                .toUriString();

        // API呼び出し
        try {
            String jsonResponse = restTemplate.getForObject(url, String.class);

            // JSONパース（簡易的にJacksonを使用）
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);
            JsonNode results = root.path("results");

            List<Map<String, Object>> movies = new ArrayList<>();
            if (results.isArray()) {
                for (JsonNode node : results) {
                    // 必要なデータだけ抽出
                    movies.add(Map.of(
                            "id", node.path("id").asInt(),
                            "title", node.path("title").asText(),
                            "overview", node.path("overview").asText(),
                            // 画像パスはベースURLが必要
                            "poster_path", "https://image.tmdb.org/t/p/w200" + node.path("poster_path").asText()
                    ));
                }
            }
            return movies;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}