package org.example.movierecommendation.controller;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.dto.WatchListRequest;
import org.example.movierecommendation.dto.WatchListResponse;
import org.example.movierecommendation.entity.WatchList;
import org.example.movierecommendation.service.WatchListService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
public class WatchListApiController {

    private final WatchListService watchListService;

    @GetMapping
    public ResponseEntity<List<WatchListResponse>> getWatchList(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<WatchList> watchList = watchListService.getUserWatchList(userDetails.getUsername());
        List<WatchListResponse> response = watchList.stream()
                .map(item -> new WatchListResponse(
                        item.getId(),
                        item.getTmdbId(),
                        item.getTitle(),
                        item.getPosterPath()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> addToWatchList(
            @RequestBody WatchListRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            watchListService.addToWatchList(
                    userDetails.getUsername(),
                    request.getMovieId(),
                    request.getTitle(),
                    request.getPosterPath()
            );

            Map<String, String> response = new HashMap<>();
            response.put("message", "Movie added to watchlist successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> removeFromWatchList(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            watchListService.removeFromWatchList(userDetails.getUsername(), id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Movie removed from watchlist successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/check/{tmdbId}")
    public ResponseEntity<Map<String, Boolean>> checkWatchList(
            @PathVariable Integer tmdbId,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        boolean isInWatchList = watchListService.isInWatchList(userDetails.getUsername(), tmdbId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("isInWatchList", isInWatchList);
        return ResponseEntity.ok(response);
    }
}
