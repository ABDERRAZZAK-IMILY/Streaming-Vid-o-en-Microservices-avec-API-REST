package com.backend.user_service.controller;

import com.backend.user_service.dto.WatchlistDTO;
import com.backend.user_service.service.WatchlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
public class WatchlistController {

    private final WatchlistService watchlistService;

    @PostMapping
    public ResponseEntity<WatchlistDTO> addToWatchlist(
            @RequestParam Long userId,
            @RequestParam Long videoId) {
        WatchlistDTO added = watchlistService.addToWatchlist(userId, videoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(added);
    }

    @DeleteMapping
    public ResponseEntity<Void> removeFromWatchlist(
            @RequestParam Long userId,
            @RequestParam Long videoId) {
        watchlistService.removeFromWatchlist(userId, videoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<WatchlistDTO>> getUserWatchlist(@PathVariable Long userId) {
        return ResponseEntity.ok(watchlistService.getUserWatchlist(userId));
    }
}
