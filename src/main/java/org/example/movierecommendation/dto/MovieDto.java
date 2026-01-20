package org.example.movierecommendation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class MovieDto {
    private Long id;
    private String title;
    private String overview;

    @JsonProperty("poster_path")
    private String posterPath;

    @JsonProperty("backdrop_path")
    private String backdropPath;

    @JsonProperty("release_date")
    private String releaseDate;

    @JsonProperty("vote_average")
    private Double rating;

    @JsonProperty("vote_count")
    private Integer voteCount;

    private Integer runtime;

    private List<Genre> genres;

    @JsonProperty("original_language")
    private String originalLanguage;

    @JsonProperty("original_title")
    private String originalTitle;

    private String tagline;

    @Data
    public static class Genre {
        private Integer id;
        private String name;
    }

    // --- ヘルパーメソッド ---

    // HTML(Thymeleaf)から ${movie.posterUrl} で呼び出せるようになります
    public String getPosterUrl() {
        if (posterPath == null) {
            // 画像がない場合のダミー画像（必要なら変更してください）
            return "https://via.placeholder.com/500x750?text=No+Image";
        }
        // TMDBの画像ベースURL + パス
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }

    public String getBackdropUrl() {
        if (backdropPath == null) return "";
        return "https://image.tmdb.org/t/p/original" + backdropPath;
    }

    public String getRuntimeFormatted() {
        if (runtime == null) return "不明";
        int hours = runtime / 60;
        int minutes = runtime % 60;
        return hours + "時間" + minutes + "分";
    }

    public String getGenreNames() {
        if (genres == null || genres.isEmpty()) return "";
        return genres.stream()
                .map(Genre::getName)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }

    public String getReleaseYear() {
        if (releaseDate == null || releaseDate.isEmpty()) return "";
        return releaseDate.substring(0, 4);
    }
}
