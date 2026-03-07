package com.backend.user_service.controller;

import com.backend.user_service.dto.WatchHistoryDTO;
import com.backend.user_service.service.WatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class WatchHistoryController {

    private final WatchHistoryService watchHistoryService;

    @PostMapping
    public ResponseEntity<WatchHistoryDTO> recordWatch(@RequestBody WatchHistoryDTO dto) {
        WatchHistoryDTO recorded = watchHistoryService.recordWatch(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(recorded);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<WatchHistoryDTO>> getUserHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(watchHistoryService.getUserHistory(userId));
    }
}
