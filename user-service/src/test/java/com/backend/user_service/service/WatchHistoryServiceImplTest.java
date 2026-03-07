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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WatchHistoryServiceImplTest {

    @Mock
    private WatchHistoryRepository watchHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WatchlistRepository watchlistRepository;

    @Mock
    private WatchHistoryMapper watchHistoryMapper;

    @Mock
    private VideoClient videoClient;

    @InjectMocks
    private WatchHistoryServiceImpl watchHistoryService;

    private WatchHistory history;
    private WatchHistoryDTO historyDTO;
    private VideoDTO videoDTO;

    @BeforeEach
    void setUp() {
        history = WatchHistory.builder()
                .id(1L)
                .userId(1L)
                .videoId(1L)
                .watchedAt(LocalDateTime.now())
                .progressTime(60)
                .completed(false)
                .build();

        historyDTO = WatchHistoryDTO.builder()
                .id(1L)
                .userId(1L)
                .videoId(1L)
                .watchedAt(LocalDateTime.now())
                .progressTime(60)
                .completed(false)
                .build();

        videoDTO = VideoDTO.builder()
                .id(1L)
                .title("Inception")
                .build();
    }

    @Test
    void recordWatch_shouldReturnRecordedHistory() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(videoClient.getVideoById(1L)).thenReturn(videoDTO);
        when(watchHistoryMapper.toEntity(any(WatchHistoryDTO.class))).thenReturn(history);
        when(watchHistoryRepository.save(any(WatchHistory.class))).thenReturn(history);
        when(watchHistoryMapper.toDTO(any(WatchHistory.class))).thenReturn(historyDTO);

        WatchHistoryDTO result = watchHistoryService.recordWatch(historyDTO);

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(1L);
        verify(watchHistoryRepository).save(any(WatchHistory.class));
    }

    @Test
    void recordWatch_shouldThrow_whenUserNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        WatchHistoryDTO dto = WatchHistoryDTO.builder().userId(99L).videoId(1L).build();

        assertThatThrownBy(() -> watchHistoryService.recordWatch(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void getUserHistory_shouldReturnEnrichedHistory() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(watchHistoryRepository.findByUserId(1L)).thenReturn(Arrays.asList(history));
        when(watchHistoryMapper.toDTO(any(WatchHistory.class))).thenReturn(historyDTO);
        when(videoClient.getVideoById(1L)).thenReturn(videoDTO);

        List<WatchHistoryDTO> result = watchHistoryService.getUserHistory(1L);

        assertThat(result).hasSize(1);
    }

    @Test
    void getUserStats_shouldReturnCorrectStats() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(watchHistoryRepository.countByUserId(1L)).thenReturn(10L);
        when(watchHistoryRepository.countByUserIdAndCompleted(1L, true)).thenReturn(7L);
        when(watchHistoryRepository.countByUserIdAndCompleted(1L, false)).thenReturn(3L);
        when(watchlistRepository.findByUserId(1L)).thenReturn(Collections.emptyList());

        WatchStatsDTO result = watchHistoryService.getUserStats(1L);

        assertThat(result.getTotalWatched()).isEqualTo(10);
        assertThat(result.getCompletedCount()).isEqualTo(7);
        assertThat(result.getInProgressCount()).isEqualTo(3);
        assertThat(result.getWatchlistSize()).isEqualTo(0);
    }

    @Test
    void getUserStats_shouldThrow_whenUserNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> watchHistoryService.getUserStats(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
