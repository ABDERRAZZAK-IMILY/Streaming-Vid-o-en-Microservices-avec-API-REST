package com.backend.video_service.service;

import com.backend.video_service.dto.VideoDTO;
import com.backend.video_service.entity.Video;
import com.backend.video_service.enums.VideoCategory;
import com.backend.video_service.enums.VideoType;
import com.backend.video_service.exception.ResourceNotFoundException;
import com.backend.video_service.mapper.VideoMapper;
import com.backend.video_service.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class VideoServiceImpl implements VideoService {

    private final VideoRepository videoRepository;
    private final VideoMapper videoMapper;

    @Override
    public VideoDTO createVideo(VideoDTO videoDTO) {
        Video video = videoMapper.toEntity(videoDTO);
        video.setId(null);
        Video saved = videoRepository.save(video);
        return videoMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VideoDTO getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return videoMapper.toDTO(video);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDTO> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(videoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VideoDTO updateVideo(Long id, VideoDTO videoDTO) {
        Video existing = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));

        existing.setTitle(videoDTO.getTitle());
        existing.setDescription(videoDTO.getDescription());
        existing.setThumbnailUrl(videoDTO.getThumbnailUrl());
        existing.setTrailerUrl(videoDTO.getTrailerUrl());
        existing.setDuration(videoDTO.getDuration());
        existing.setReleaseYear(videoDTO.getReleaseYear());
        existing.setType(videoDTO.getType());
        existing.setCategory(videoDTO.getCategory());
        existing.setRating(videoDTO.getRating());
        existing.setDirector(videoDTO.getDirector());
        existing.setCast(videoDTO.getCast());

        Video updated = videoRepository.save(existing);
        return videoMapper.toDTO(updated);
    }

    @Override
    public void deleteVideo(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found with id: " + id);
        }
        videoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDTO> getVideosByType(VideoType type) {
        return videoRepository.findByType(type).stream()
                .map(videoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDTO> getVideosByCategory(VideoCategory category) {
        return videoRepository.findByCategory(category).stream()
                .map(videoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDTO> searchVideosByTitle(String title) {
        return videoRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(videoMapper::toDTO)
                .collect(Collectors.toList());
    }
}
