package org.example.movierecommendation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WatchListResponse {
    private Long id;
    private Integer tmdbId;
    private String title;
    private String posterPath;

    public String getPosterUrl() {
        if (posterPath == null || posterPath.isEmpty()) {
            return "https://via.placeholder.com/500x750?text=No+Image";
        }
        if (posterPath.startsWith("http")) {
            return posterPath;
        }
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }
}
