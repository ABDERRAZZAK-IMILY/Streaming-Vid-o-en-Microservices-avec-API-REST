package com.backend.video_service.service;

import com.backend.video_service.dto.VideoDTO;
import com.backend.video_service.enums.VideoCategory;
import com.backend.video_service.enums.VideoType;

import java.util.List;

public interface VideoService {

    VideoDTO createVideo(VideoDTO videoDTO);

    VideoDTO getVideoById(Long id);

    List<VideoDTO> getAllVideos();

    VideoDTO updateVideo(Long id, VideoDTO videoDTO);

    void deleteVideo(Long id);

    List<VideoDTO> getVideosByType(VideoType type);

    List<VideoDTO> getVideosByCategory(VideoCategory category);

    List<VideoDTO> searchVideosByTitle(String title);
}
