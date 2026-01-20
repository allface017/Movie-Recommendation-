package org.example.movierecommendation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WatchListRequest {
    private Integer movieId;
    private String title;
    private String posterPath;
}
