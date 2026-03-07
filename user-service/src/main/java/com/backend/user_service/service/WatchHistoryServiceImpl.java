package com.backend.user_service.service;

import com.backend.user_service.client.VideoClient;
import com.backend.user_service.dto.VideoDTO;
import com.backend.user_service.dto.WatchHistoryDTO;
import com.backend.user_service.dto.WatchStatsDTO;
import com.backend.user_service.entity.WatchHistory;
import com.backend.user_service.exception.ResourceNotFoundException;
import com.backend.user_service.mapper.WatchHistoryMapper;
import com.backend.user_service.repository.UserRepository;
import com.backend.user_service.repository.WatchHistoryRepository;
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
public class WatchHistoryServiceImpl implements WatchHistoryService {

    private final WatchHistoryRepository watchHistoryRepository;
    private final UserRepository userRepository;
    private final WatchlistRepository watchlistRepository;
    private final WatchHistoryMapper watchHistoryMapper;
    private final VideoClient videoClient;

    @Override
    public WatchHistoryDTO recordWatch(WatchHistoryDTO dto) {
        if (!userRepository.existsById(dto.getUserId())) {
            throw new ResourceNotFoundException("User not found with id: " + dto.getUserId());
        }

        // Validate video exists via Feign
        try {
            videoClient.getVideoById(dto.getVideoId());
        } catch (Exception e) {
            throw new ResourceNotFoundException("Video not found with id: " + dto.getVideoId());
        }

        WatchHistory history = watchHistoryMapper.toEntity(dto);
        history.setId(null);
        WatchHistory saved = watchHistoryRepository.save(history);
        return watchHistoryMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WatchHistoryDTO> getUserHistory(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        return watchHistoryRepository.findByUserId(userId).stream()
                .map(h -> {
                    WatchHistoryDTO dto = watchHistoryMapper.toDTO(h);
                    try {
                        VideoDTO video = videoClient.getVideoById(h.getVideoId());
                        dto.setVideo(video);
                    } catch (Exception e) {
                        log.warn("Could not fetch video {} for history enrichment", h.getVideoId());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public WatchStatsDTO getUserStats(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        long totalWatched = watchHistoryRepository.countByUserId(userId);
        long completedCount = watchHistoryRepository.countByUserIdAndCompleted(userId, true);
        long inProgressCount = watchHistoryRepository.countByUserIdAndCompleted(userId, false);
        long watchlistSize = watchlistRepository.findByUserId(userId).size();

        return WatchStatsDTO.builder()
                .userId(userId)
                .totalWatched(totalWatched)
                .completedCount(completedCount)
                .inProgressCount(inProgressCount)
                .watchlistSize(watchlistSize)
                .build();
    }
}
