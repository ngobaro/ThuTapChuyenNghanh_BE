package com.fernirx.music_service.service;

import com.fernirx.music_service.dto.request.ArtistCreateRequest;
import com.fernirx.music_service.dto.request.ArtistUpdateRequest;
import com.fernirx.music_service.dto.response.ArtistResponse;
import com.fernirx.music_service.entity.Artist;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.mapper.ArtistMapper;
import com.fernirx.music_service.repository.ArtistRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArtistService {
    ArtistRepository artistRepository;
    ArtistMapper artistMapper;

    public ArtistResponse getArtistInfo() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();
        log.info("getMyInfo : {}", name);
        Artist artist = artistRepository.findByArtistname(name)
                .orElseThrow(() -> new AppException(ErrorCode.ARTIST_NOT_FOUND));
        return artistMapper.toArtistResponse(artist);
    }

    @PreAuthorize("hasRole('ADMIN')")  // Chỉ admin mới tạo được
    public ArtistResponse createArtist(ArtistCreateRequest request) {

        // Kiểm tra trùng artistname
        if (artistRepository.existsByArtistname(request.getArtistname())) {
            throw new AppException(ErrorCode.ARTIST_EXISTED);
        }

        Artist artist = artistMapper.toArtist(request);

        return artistMapper.toArtistResponse(artistRepository.save(artist));
    }

    public List<ArtistResponse> getArtists() {
        return artistMapper.toArtistResponses(artistRepository.findAll());
    }

    public ArtistResponse getArtist(Integer id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ARTIST_NOT_FOUND));
        return artistMapper.toArtistResponse(artist);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ArtistResponse updateArtist(Integer id, ArtistUpdateRequest request) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ARTIST_NOT_FOUND));
        artistMapper.updateArtist(artist, request);
        return artistMapper.toArtistResponse(artistRepository.save(artist));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void deleteArtist(Integer id) {
        if (!artistRepository.existsById(id)) {
            throw new AppException(ErrorCode.ARTIST_NOT_FOUND);
        }
        artistRepository.deleteById(id);
    }
}