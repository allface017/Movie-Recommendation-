package org.example.movierecommendation.dto;

import lombok.Data;

import java.util.List;

@Data
public class GenreResponse {
    private List<GenreDto> genres;
}
