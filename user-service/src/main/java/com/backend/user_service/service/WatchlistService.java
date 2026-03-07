package com.backend.user_service.service;

import com.backend.user_service.dto.WatchlistDTO;

import java.util.List;

public interface WatchlistService {

    WatchlistDTO addToWatchlist(Long userId, Long videoId);

    void removeFromWatchlist(Long userId, Long videoId);

    List<WatchlistDTO> getUserWatchlist(Long userId);
}
