package com.backend.user_service.mapper;

import com.backend.user_service.dto.WatchlistDTO;
import com.backend.user_service.entity.Watchlist;
import org.springframework.stereotype.Component;

@Component
public class WatchlistMapper {

    public WatchlistDTO toDTO(Watchlist watchlist) {
        if (watchlist == null)
            return null;
        return WatchlistDTO.builder()
                .id(watchlist.getId())
                .userId(watchlist.getUserId())
                .videoId(watchlist.getVideoId())
                .addedAt(watchlist.getAddedAt())
                .build();
    }

    public Watchlist toEntity(WatchlistDTO dto) {
        if (dto == null)
            return null;
        return Watchlist.builder()
                .id(dto.getId())
                .userId(dto.getUserId())
                .videoId(dto.getVideoId())
                .addedAt(dto.getAddedAt())
                .build();
    }
}
