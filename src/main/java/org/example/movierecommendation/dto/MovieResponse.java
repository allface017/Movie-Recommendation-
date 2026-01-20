package org.example.movierecommendation.dto;

import lombok.Data;

import java.util.List;

@Data
public class MovieResponse {
    private int page;
    private List<MovieDto> results;
    private int total_pages;
}
