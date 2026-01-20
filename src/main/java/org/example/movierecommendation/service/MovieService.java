package org.example.movierecommendation.service;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.config.TmdbConfig;
import org.example.movierecommendation.dto.MovieDto;
import org.example.movierecommendation.dto.MovieResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final WebClient tmdbWebClient;
    private final TmdbConfig tmdbConfig;
    
    private static final Map<String, Integer> MOOD_TO_GENRE = new HashMap<>();
    
    static {
        MOOD_TO_GENRE.put("cry", 18);      // Drama
        MOOD_TO_GENRE.put("laugh", 35);    // Comedy
        MOOD_TO_GENRE.put("scared", 27);   // Horror
        MOOD_TO_GENRE.put("excited", 28);  // Action
        MOOD_TO_GENRE.put("relax", 16);    // Animation
    }

    public List<MovieDto> getPopularMovies() {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/popular")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("page", 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .map(MovieResponse::getResults)
                .block();
    }
    
    public List<MovieDto> getMoviesByMood(String mood) {
        Integer genreId = MOOD_TO_GENRE.get(mood);
        
        if (genreId == null) {
            return getPopularMovies();
        }
        
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/discover/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("with_genres", genreId)
                        .queryParam("sort_by", "popularity.desc")
                        .queryParam("page", 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .map(MovieResponse::getResults)
                .block();
    }

    public List<MovieDto> searchMovies(String query) {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("query", query)
                        .queryParam("page", 1)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .map(MovieResponse::getResults)
                .block();
    }

    public List<MovieDto> getRecommendations(Long movieId) {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/{movieId}/recommendations")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .build(movieId))
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .map(MovieResponse::getResults)
                .block();
    }

    public MovieDto getMovieDetails(Long movieId) {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/{movieId}")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .build(movieId))
                .retrieve()
                .bodyToMono(MovieDto.class)
                .block();
    }
}
