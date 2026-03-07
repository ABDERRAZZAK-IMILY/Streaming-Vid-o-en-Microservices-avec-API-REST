package com.backend.video_service.service;

import com.backend.video_service.dto.VideoDTO;
import com.backend.video_service.entity.Video;
import com.backend.video_service.enums.VideoCategory;
import com.backend.video_service.enums.VideoType;
import com.backend.video_service.exception.ResourceNotFoundException;
import com.backend.video_service.mapper.VideoMapper;
import com.backend.video_service.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceImplTest {

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private VideoMapper videoMapper;

    @InjectMocks
    private VideoServiceImpl videoService;

    private Video video;
    private VideoDTO videoDTO;

    @BeforeEach
    void setUp() {
        video = Video.builder()
                .id(1L)
                .title("Inception")
                .description("A mind-bending thriller")
                .thumbnailUrl("https://example.com/inception.jpg")
                .trailerUrl("https://www.youtube.com/embed/YoHD9XEInc0")
                .duration(148)
                .releaseYear(2010)
                .type(VideoType.FILM)
                .category(VideoCategory.SCIENCE_FICTION)
                .rating(8.8)
                .director("Christopher Nolan")
                .cast("Leonardo DiCaprio, Tom Hardy")
                .build();

        videoDTO = VideoDTO.builder()
                .id(1L)
                .title("Inception")
                .description("A mind-bending thriller")
                .thumbnailUrl("https://example.com/inception.jpg")
                .trailerUrl("https://www.youtube.com/embed/YoHD9XEInc0")
                .duration(148)
                .releaseYear(2010)
                .type(VideoType.FILM)
                .category(VideoCategory.SCIENCE_FICTION)
                .rating(8.8)
                .director("Christopher Nolan")
                .cast("Leonardo DiCaprio, Tom Hardy")
                .build();
    }

    @Test
    void createVideo_shouldReturnCreatedVideo() {
        when(videoMapper.toEntity(any(VideoDTO.class))).thenReturn(video);
        when(videoRepository.save(any(Video.class))).thenReturn(video);
        when(videoMapper.toDTO(any(Video.class))).thenReturn(videoDTO);

        VideoDTO result = videoService.createVideo(videoDTO);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Inception");
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void getVideoById_shouldReturnVideo_whenExists() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(videoMapper.toDTO(video)).thenReturn(videoDTO);

        VideoDTO result = videoService.getVideoById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getVideoById_shouldThrowException_whenNotFound() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.getVideoById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Video not found");
    }

    @Test
    void getAllVideos_shouldReturnList() {
        when(videoRepository.findAll()).thenReturn(Arrays.asList(video));
        when(videoMapper.toDTO(any(Video.class))).thenReturn(videoDTO);

        List<VideoDTO> result = videoService.getAllVideos();

        assertThat(result).hasSize(1);
    }

    @Test
    void updateVideo_shouldReturnUpdatedVideo() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(videoRepository.save(any(Video.class))).thenReturn(video);
        when(videoMapper.toDTO(any(Video.class))).thenReturn(videoDTO);

        VideoDTO result = videoService.updateVideo(1L, videoDTO);

        assertThat(result).isNotNull();
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void deleteVideo_shouldDeleteWhenExists() {
        when(videoRepository.existsById(1L)).thenReturn(true);

        videoService.deleteVideo(1L);

        verify(videoRepository).deleteById(1L);
    }

    @Test
    void deleteVideo_shouldThrowException_whenNotFound() {
        when(videoRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> videoService.deleteVideo(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getVideosByType_shouldReturnFilteredList() {
        when(videoRepository.findByType(VideoType.FILM)).thenReturn(Arrays.asList(video));
        when(videoMapper.toDTO(any(Video.class))).thenReturn(videoDTO);

        List<VideoDTO> result = videoService.getVideosByType(VideoType.FILM);

        assertThat(result).hasSize(1);
    }

    @Test
    void getVideosByCategory_shouldReturnFilteredList() {
        when(videoRepository.findByCategory(VideoCategory.SCIENCE_FICTION)).thenReturn(Arrays.asList(video));
        when(videoMapper.toDTO(any(Video.class))).thenReturn(videoDTO);

        List<VideoDTO> result = videoService.getVideosByCategory(VideoCategory.SCIENCE_FICTION);

        assertThat(result).hasSize(1);
    }

    @Test
    void searchVideosByTitle_shouldReturnMatchingVideos() {
        when(videoRepository.findByTitleContainingIgnoreCase("Inception")).thenReturn(Arrays.asList(video));
        when(videoMapper.toDTO(any(Video.class))).thenReturn(videoDTO);

        List<VideoDTO> result = videoService.searchVideosByTitle("Inception");

        assertThat(result).hasSize(1);
    }
}
