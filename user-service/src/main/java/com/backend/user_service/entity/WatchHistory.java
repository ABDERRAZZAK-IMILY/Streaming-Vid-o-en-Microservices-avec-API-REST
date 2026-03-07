package com.backend.user_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "watch_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WatchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long videoId;

    @Column(nullable = false)
    private LocalDateTime watchedAt;

    private Integer progressTime;

    @Column(nullable = false)
    private Boolean completed;

    @PrePersist
    protected void onCreate() {
        this.watchedAt = LocalDateTime.now();
        if (this.completed == null) {
            this.completed = false;
        }
    }
}
