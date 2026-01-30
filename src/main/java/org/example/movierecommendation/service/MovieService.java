package org.example.movierecommendation.service;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.config.TmdbConfig;
import org.example.movierecommendation.dto.GenreDto;
import org.example.movierecommendation.dto.GenreResponse;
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
        MOOD_TO_GENRE.put("romantic", 10749); // Romance
        MOOD_TO_GENRE.put("adventure", 12);   // Adventure
        MOOD_TO_GENRE.put("think", 878);      // Science Fiction
    }

    public List<MovieDto> getPopularMovies() {
        return getPopularMovies(1);
    }

    public MovieResponse getPopularMoviesWithPagination(int page) {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/popular")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .block();
    }
    
    public List<MovieDto> getPopularMovies(int page) {
        MovieResponse response = getPopularMoviesWithPagination(page);
        return response != null ? response.getResults() : List.of();
    }
    
    public List<MovieDto> getMoviesByMood(String mood) {
        return getMoviesByMood(mood, 1);
    }

    public MovieResponse getMoviesByMoodWithPagination(String mood, int page) {
        return getMoviesByMoodWithPagination(mood, "popularity.desc", page);
    }
    
    public MovieResponse getMoviesByMoodWithPagination(String mood, String sortBy, int page) {
        Integer genreId = MOOD_TO_GENRE.get(mood);
        
        if (genreId == null) {
            return getPopularMoviesWithPagination(page);
        }
        
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/discover/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("with_genres", genreId)
                        .queryParam("sort_by", sortBy)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .block();
    }
    
    public List<MovieDto> getMoviesByMood(String mood, int page) {
        MovieResponse response = getMoviesByMoodWithPagination(mood, page);
        return response != null ? response.getResults() : List.of();
    }

    public List<MovieDto> searchMovies(String query) {
        return searchMovies(query, 1);
    }

    public MovieResponse searchMoviesWithPagination(String query, int page) {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("query", query)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .block();
    }
    
    public List<MovieDto> searchMovies(String query, int page) {
        MovieResponse response = searchMoviesWithPagination(query, page);
        return response != null ? response.getResults() : List.of();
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

    public List<GenreDto> getGenres() {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/genre/movie/list")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .build())
                .retrieve()
                .bodyToMono(GenreResponse.class)
                .map(GenreResponse::getGenres)
                .block();
    }

    public List<MovieDto> getMoviesByGenre(Integer genreId) {
        return getMoviesByGenre(genreId, "popularity.desc", 1);
    }

    public MovieResponse getMoviesByGenreWithPagination(Integer genreId, String sortBy, int page) {
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/discover/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("with_genres", genreId)
                        .queryParam("sort_by", sortBy)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .block();
    }
    
    public List<MovieDto> getMoviesByGenre(Integer genreId, String sortBy, int page) {
        MovieResponse response = getMoviesByGenreWithPagination(genreId, sortBy, page);
        return response != null ? response.getResults() : List.of();
    }

    public MovieResponse getMoviesByMultipleGenresWithPagination(List<Integer> genreIds, String sortBy, int page) {
        String genresParam = genreIds.stream()
                .map(String::valueOf)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/discover/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("with_genres", genresParam)
                        .queryParam("sort_by", sortBy)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .block();
    }
    
    public List<MovieDto> getMoviesByMultipleGenres(List<Integer> genreIds, String sortBy, int page) {
        MovieResponse response = getMoviesByMultipleGenresWithPagination(genreIds, sortBy, page);
        return response != null ? response.getResults() : List.of();
    }

    public MovieResponse searchMoviesWithGenresAndPagination(String query, List<Integer> genreIds, String sortBy, int page) {
        String genresParam = genreIds.stream()
                .map(String::valueOf)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
        
        return tmdbWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/discover/movie")
                        .queryParam("language", tmdbConfig.getLanguage())
                        .queryParam("with_genres", genresParam)
                        .queryParam("sort_by", sortBy)
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(MovieResponse.class)
                .block();
    }
}
