package com.backend.user_service.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WatchStatsDTO {

    private Long userId;
    private long totalWatched;
    private long completedCount;
    private long inProgressCount;
    private long watchlistSize;
}
