package com.backend.user_service.service;

import com.backend.user_service.client.VideoClient;
import com.backend.user_service.dto.VideoDTO;
import com.backend.user_service.dto.WatchlistDTO;
import com.backend.user_service.entity.Watchlist;
import com.backend.user_service.exception.ResourceNotFoundException;
import com.backend.user_service.mapper.WatchlistMapper;
import com.backend.user_service.repository.UserRepository;
import com.backend.user_service.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class WatchlistServiceImpl implements WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;
    private final WatchlistMapper watchlistMapper;
    private final VideoClient videoClient;

    @Override
    public WatchlistDTO addToWatchlist(Long userId, Long videoId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        // Validate video exists via Feign
        try {
            videoClient.getVideoById(videoId);
        } catch (Exception e) {
            throw new ResourceNotFoundException("Video not found with id: " + videoId);
        }

        if (watchlistRepository.existsByUserIdAndVideoId(userId, videoId)) {
            throw new IllegalArgumentException("Video already in watchlist");
        }

        Watchlist watchlist = Watchlist.builder()
                .userId(userId)
                .videoId(videoId)
                .build();

        Watchlist saved = watchlistRepository.save(watchlist);
        return watchlistMapper.toDTO(saved);
    }

    @Override
    public void removeFromWatchlist(Long userId, Long videoId) {
        if (!watchlistRepository.existsByUserIdAndVideoId(userId, videoId)) {
            throw new ResourceNotFoundException("Watchlist entry not found");
        }
        watchlistRepository.deleteByUserIdAndVideoId(userId, videoId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WatchlistDTO> getUserWatchlist(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        return watchlistRepository.findByUserId(userId).stream()
                .map(w -> {
                    WatchlistDTO dto = watchlistMapper.toDTO(w);
                    try {
                        VideoDTO video = videoClient.getVideoById(w.getVideoId());
                        dto.setVideo(video);
                    } catch (Exception e) {
                        log.warn("Could not fetch video {} for watchlist enrichment", w.getVideoId());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
