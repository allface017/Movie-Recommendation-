package org.example.movierecommendation.service;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.entity.User;
import org.example.movierecommendation.entity.WatchList;
import org.example.movierecommendation.repository.UserRepository;
import org.example.movierecommendation.repository.WatchListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WatchListService {

    private final WatchListRepository watchListRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<WatchList> getUserWatchList(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return watchListRepository.findByUserId(user.getId());
    }

    @Transactional
    public WatchList addToWatchList(String username, Integer tmdbId, String title, String posterPath) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // 既に追加されているかチェック
        if (watchListRepository.existsByUserIdAndTmdbId(user.getId(), tmdbId)) {
            throw new RuntimeException("Movie already in watchlist");
        }

        WatchList watchList = new WatchList();
        watchList.setUser(user);
        watchList.setTmdbId(tmdbId);
        watchList.setTitle(title);
        watchList.setPosterPath(posterPath);

        return watchListRepository.save(watchList);
    }

    @Transactional
    public void removeFromWatchList(String username, Long watchListId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        WatchList watchList = watchListRepository.findById(watchListId)
                .orElseThrow(() -> new RuntimeException("WatchList item not found"));

        // ユーザーが所有しているかチェック
        if (!watchList.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to remove this item");
        }

        watchListRepository.delete(watchList);
    }

    @Transactional(readOnly = true)
    public boolean isInWatchList(String username, Integer tmdbId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return watchListRepository.existsByUserIdAndTmdbId(user.getId(), tmdbId);
    }
}
