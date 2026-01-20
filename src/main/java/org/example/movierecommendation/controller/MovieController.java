package org.example.movierecommendation.controller;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.dto.MovieDto;
import org.example.movierecommendation.service.MovieService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;
    
    private static final Map<String, String> MOOD_TITLES = new HashMap<>();
    private static final Map<String, String> MOOD_DESCRIPTIONS = new HashMap<>();
    
    static {
        MOOD_TITLES.put("cry", "泣きたい気分");
        MOOD_TITLES.put("laugh", "笑いたい気分");
        MOOD_TITLES.put("scared", "怖い気分");
        MOOD_TITLES.put("excited", "興奮したい気分");
        MOOD_TITLES.put("relax", "癒されたい気分");
        
        MOOD_DESCRIPTIONS.put("cry", "感動のドラマ作品を集めました");
        MOOD_DESCRIPTIONS.put("laugh", "楽しいコメディ作品を集めました");
        MOOD_DESCRIPTIONS.put("scared", "スリリングなホラー作品を集めました");
        MOOD_DESCRIPTIONS.put("excited", "爽快なアクション作品を集めました");
        MOOD_DESCRIPTIONS.put("relax", "心温まるアニメ作品を集めました");
    }

    @GetMapping("/movies")
    public String movies(Model model) {
        List<MovieDto> movies = movieService.getPopularMovies();
        model.addAttribute("movies", movies);
        return "search-results";
    }
    
    @GetMapping("/movies/mood/{mood}")
    public String moviesByMood(@PathVariable String mood, Model model, Principal principal) {
        List<MovieDto> movies = movieService.getMoviesByMood(mood);
        
        model.addAttribute("movies", movies);
        model.addAttribute("mood", mood);
        model.addAttribute("moodTitle", MOOD_TITLES.getOrDefault(mood, "おすすめ映画"));
        model.addAttribute("moodDescription", MOOD_DESCRIPTIONS.getOrDefault(mood, "あなたにぴったりの映画を集めました"));
        
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        
        return "search-results";
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "q", required = false) String query, Model model, Principal principal) {
        List<MovieDto> movies;

        if (query != null && !query.isEmpty()) {
            movies = movieService.searchMovies(query);
        } else {
            movies = movieService.getPopularMovies();
        }

        model.addAttribute("movies", movies);
        model.addAttribute("query", query);
        
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }

        return "search-results";
    }

    @GetMapping("/movies/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        MovieDto movie = movieService.getMovieDetails(id);
        List<MovieDto> recommendations = movieService.getRecommendations(id);

        model.addAttribute("movie", movie);
        model.addAttribute("recommendations", recommendations);

        return "movie-details";
    }
}
