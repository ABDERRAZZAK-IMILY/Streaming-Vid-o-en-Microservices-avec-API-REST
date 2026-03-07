package com.backend.user_service.repository;

import com.backend.user_service.entity.WatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {

    List<WatchHistory> findByUserId(Long userId);

    List<WatchHistory> findByUserIdAndVideoId(Long userId, Long videoId);

    long countByUserId(Long userId);

    long countByUserIdAndCompleted(Long userId, Boolean completed);
}
