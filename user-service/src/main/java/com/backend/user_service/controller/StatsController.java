package com.backend.user_service.controller;

import com.backend.user_service.dto.WatchStatsDTO;
import com.backend.user_service.service.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final WatchHistoryService watchHistoryService;

    @GetMapping("/{userId}")
    public ResponseEntity<WatchStatsDTO> getUserStats(@PathVariable Long userId) {
        return ResponseEntity.ok(watchHistoryService.getUserStats(userId));
    }
}
