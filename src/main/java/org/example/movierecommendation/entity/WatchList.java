package org.example.movierecommendation.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "watch_list")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WatchList {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "tmdb_id", nullable = false)
    private Integer tmdbId;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(name = "poster_path", length = 255)
    private String posterPath;
}
