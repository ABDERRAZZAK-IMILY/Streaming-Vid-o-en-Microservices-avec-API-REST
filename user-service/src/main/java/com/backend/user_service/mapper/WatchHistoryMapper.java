package com.backend.user_service.mapper;

import com.backend.user_service.dto.WatchHistoryDTO;
import com.backend.user_service.entity.WatchHistory;
import org.springframework.stereotype.Component;

@Component
public class WatchHistoryMapper {

    public WatchHistoryDTO toDTO(WatchHistory history) {
        if (history == null)
            return null;
        return WatchHistoryDTO.builder()
                .id(history.getId())
                .userId(history.getUserId())
                .videoId(history.getVideoId())
                .watchedAt(history.getWatchedAt())
                .progressTime(history.getProgressTime())
                .completed(history.getCompleted())
                .build();
    }

    public WatchHistory toEntity(WatchHistoryDTO dto) {
        if (dto == null)
            return null;
        return WatchHistory.builder()
                .id(dto.getId())
                .userId(dto.getUserId())
                .videoId(dto.getVideoId())
                .watchedAt(dto.getWatchedAt())
                .progressTime(dto.getProgressTime())
                .completed(dto.getCompleted())
                .build();
    }
}
