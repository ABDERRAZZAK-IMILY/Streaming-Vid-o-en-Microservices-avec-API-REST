package com.backend.user_service.service;

import com.backend.user_service.dto.WatchHistoryDTO;
import com.backend.user_service.dto.WatchStatsDTO;

import java.util.List;

public interface WatchHistoryService {

    WatchHistoryDTO recordWatch(WatchHistoryDTO watchHistoryDTO);

    List<WatchHistoryDTO> getUserHistory(Long userId);

    WatchStatsDTO getUserStats(Long userId);
}
