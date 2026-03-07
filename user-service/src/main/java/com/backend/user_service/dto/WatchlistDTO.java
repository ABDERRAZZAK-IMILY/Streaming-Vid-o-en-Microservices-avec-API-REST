package com.backend.user_service.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WatchlistDTO {

    private Long id;
    private Long userId;
    private Long videoId;
    private LocalDateTime addedAt;
    private VideoDTO video;
}
