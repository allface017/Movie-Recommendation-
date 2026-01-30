package org.example.movierecommendation.controller;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.dto.GenreDto;
import org.example.movierecommendation.dto.MovieDto;
import org.example.movierecommendation.dto.MovieResponse;
import org.example.movierecommendation.service.MovieService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
        MOOD_TITLES.put("romantic", "恋したい気分");
        MOOD_TITLES.put("adventure", "冒険したい気分");
        MOOD_TITLES.put("think", "考えたい気分");
        
        MOOD_DESCRIPTIONS.put("cry", "感動のドラマ作品を集めました");
        MOOD_DESCRIPTIONS.put("laugh", "楽しいコメディ作品を集めました");
        MOOD_DESCRIPTIONS.put("scared", "スリリングなホラー作品を集めました");
        MOOD_DESCRIPTIONS.put("excited", "爽快なアクション作品を集めました");
        MOOD_DESCRIPTIONS.put("relax", "心温まるアニメ作品を集めました");
        MOOD_DESCRIPTIONS.put("romantic", "ロマンチックな恋愛作品を集めました");
        MOOD_DESCRIPTIONS.put("adventure", "ワクワクする冒険作品を集めました");
        MOOD_DESCRIPTIONS.put("think", "知的好奇心をくすぐるSF作品を集めました");
    }

    @ModelAttribute
    public void addGenresToModel(Model model) {
        List<GenreDto> genres = movieService.getGenres();
        model.addAttribute("genres", genres);
    }

    @GetMapping("/movies")
    public String movies(Model model) {
        List<MovieDto> movies = movieService.getPopularMovies();
        model.addAttribute("movies", movies);
        return "search-results";
    }
    
    @GetMapping("/movies/mood/{mood}")
    public String moviesByMood(
            @PathVariable String mood, 
            @RequestParam(required = false) List<Integer> genreIds,
            @RequestParam(defaultValue = "popularity.desc") String sortBy,
            @RequestParam(defaultValue = "1") int page,
            Model model, 
            Principal principal) {
        
        MovieResponse response;
        Integer baseMoodGenreId = getMoodGenreId(mood);
        
        List<Integer> effectiveGenreIds;
        if (genreIds != null && !genreIds.isEmpty()) {
            // Create a new mutable list to avoid modifying the original parameter
            effectiveGenreIds = new java.util.ArrayList<>(genreIds);
            // Add base mood genre if not already included
            if (!effectiveGenreIds.contains(baseMoodGenreId)) {
                effectiveGenreIds.add(0, baseMoodGenreId);
            }
            response = movieService.getMoviesByMultipleGenresWithPagination(effectiveGenreIds, sortBy, page);
        } else {
            // Just mood, no additional genres
            response = movieService.getMoviesByMoodWithPagination(mood, sortBy, page);
            effectiveGenreIds = List.of(baseMoodGenreId);
        }
        
        // Get genre names
        List<GenreDto> allGenres = movieService.getGenres();
        List<String> genreNames = allGenres.stream()
                .filter(g -> effectiveGenreIds.contains(g.getId()))
                .map(GenreDto::getName)
                .toList();
        
        model.addAttribute("movies", response.getResults());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", response.getTotal_pages());
        model.addAttribute("mood", mood);
        model.addAttribute("moodTitle", MOOD_TITLES.getOrDefault(mood, "おすすめ映画"));
        model.addAttribute("moodDescription", MOOD_DESCRIPTIONS.getOrDefault(mood, "あなたにぴったりの映画を集めました"));
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("selectedGenres", effectiveGenreIds);
        model.addAttribute("selectedGenreNames", genreNames);
        model.addAttribute("moodSearch", true);
        
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        
        return "search-results";
    }
    
    private Integer getMoodGenreId(String mood) {
        Map<String, Integer> moodToGenre = new HashMap<>();
        moodToGenre.put("cry", 18);
        moodToGenre.put("laugh", 35);
        moodToGenre.put("scared", 27);
        moodToGenre.put("excited", 28);
        moodToGenre.put("relax", 16);
        moodToGenre.put("romantic", 10749);
        moodToGenre.put("adventure", 12);
        moodToGenre.put("think", 878);
        return moodToGenre.getOrDefault(mood, 18);
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) List<Integer> genreIds,
            @RequestParam(defaultValue = "popularity.desc") String sortBy,
            @RequestParam(defaultValue = "1") int page,
            Model model, 
            Principal principal) {
        MovieResponse response;

        if (query != null && !query.isEmpty()) {
            if (genreIds != null && !genreIds.isEmpty()) {
                // Search with genre filter
                response = movieService.searchMoviesWithGenresAndPagination(query, genreIds, sortBy, page);
            } else {
                // Search without genre filter
                response = movieService.searchMoviesWithPagination(query, page);
            }
        } else {
            response = movieService.getPopularMoviesWithPagination(page);
        }

        model.addAttribute("movies", response.getResults());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", response.getTotal_pages());
        model.addAttribute("query", query);
        model.addAttribute("sortBy", sortBy);
        
        // Add genre filter support for search
        if (genreIds != null && !genreIds.isEmpty()) {
            List<GenreDto> allGenres = movieService.getGenres();
            List<String> genreNames = allGenres.stream()
                    .filter(g -> genreIds.contains(g.getId()))
                    .map(GenreDto::getName)
                    .toList();
            
            model.addAttribute("selectedGenres", genreIds);
            model.addAttribute("selectedGenreNames", genreNames);
            model.addAttribute("searchWithGenre", true);
        } else {
            // Enable genre filter UI for search results
            model.addAttribute("selectedGenres", List.of());
            model.addAttribute("selectedGenreNames", List.of());
            model.addAttribute("searchWithGenre", false);
        }
        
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

    @GetMapping("/movies/genre/{genreId}")
    public String moviesByGenre(
            @PathVariable Integer genreId,
            @RequestParam(defaultValue = "popularity.desc") String sortBy,
            @RequestParam(defaultValue = "1") int page,
            Model model, 
            Principal principal) {
        MovieResponse response = movieService.getMoviesByGenreWithPagination(genreId, sortBy, page);
        List<GenreDto> allGenres = movieService.getGenres();
        
        String genreName = allGenres.stream()
                .filter(g -> g.getId().equals(genreId))
                .findFirst()
                .map(GenreDto::getName)
                .orElse("ジャンル");
        
        // Create a map of genreId -> genreName for template
        Map<Integer, String> genreNameMap = new HashMap<>();
        for (GenreDto genre : allGenres) {
            genreNameMap.put(genre.getId(), genre.getName());
        }
        
        // Also create a list of genre names for selected genres
        List<String> selectedGenreNames = List.of(genreName);
        
        model.addAttribute("movies", response.getResults());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", response.getTotal_pages());
        model.addAttribute("moodTitle", "Genre: " + genreName);
        model.addAttribute("moodDescription", genreName + "の映画を集めました");
        model.addAttribute("genreId", genreId);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("selectedGenres", List.of(genreId));
        model.addAttribute("genreNameMap", genreNameMap);
        model.addAttribute("selectedGenreNames", selectedGenreNames);
        
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        
        return "search-results";
    }

    @GetMapping("/movies/genres")
    public String moviesByMultipleGenres(
            @RequestParam List<Integer> ids,
            @RequestParam(defaultValue = "popularity.desc") String sortBy,
            @RequestParam(defaultValue = "1") int page,
            Model model,
            Principal principal) {
        MovieResponse response = movieService.getMoviesByMultipleGenresWithPagination(ids, sortBy, page);
        List<GenreDto> allGenres = movieService.getGenres();
        
        List<String> genreNames = allGenres.stream()
                .filter(g -> ids.contains(g.getId()))
                .map(GenreDto::getName)
                .toList();
        
        String title = genreNames.isEmpty() ? "ジャンル" : String.join(" + ", genreNames);
        
        // Create a map of genreId -> genreName for template
        Map<Integer, String> genreNameMap = new HashMap<>();
        for (GenreDto genre : allGenres) {
            genreNameMap.put(genre.getId(), genre.getName());
        }
        
        model.addAttribute("movies", response.getResults());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", response.getTotal_pages());
        model.addAttribute("moodTitle", "ジャンル: " + title);
        model.addAttribute("moodDescription", title + "の映画を集めました");
        model.addAttribute("selectedGenres", ids);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("multiGenre", true);
        model.addAttribute("genreNameMap", genreNameMap);
        model.addAttribute("selectedGenreNames", genreNames);
        
        if (principal != null) {
            model.addAttribute("username", principal.getName());
        }
        
        return "search-results";
    }
}
