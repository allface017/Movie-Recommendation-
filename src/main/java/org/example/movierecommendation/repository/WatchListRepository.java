package org.example.movierecommendation.repository;

import org.example.movierecommendation.entity.WatchList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchListRepository extends JpaRepository<WatchList, Long> {
    
    List<WatchList> findByUserId(Long userId);
    
    Optional<WatchList> findByUserIdAndTmdbId(Long userId, Integer tmdbId);
    
    boolean existsByUserIdAndTmdbId(Long userId, Integer tmdbId);
}
